package com.projeto_pi.Projeto.PI;

import com.projeto_pi.Projeto.PI.entity.Papel;
import com.projeto_pi.Projeto.PI.entity.RegistroConsentimento;
import com.projeto_pi.Projeto.PI.entity.StatusUsuario;
import com.projeto_pi.Projeto.PI.entity.Usuario;
import com.projeto_pi.Projeto.PI.repository.RegistroConsentimentoRepository;
import com.projeto_pi.Projeto.PI.repository.UsuarioRepository;
import com.projeto_pi.Projeto.PI.service.JwtService;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Contrato de Adesão versão 2.0: texto público, aceite no cadastro e reaceite de quem estava na 1.0. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@TestPropertySource(properties = "vertice.termos.exigir-aceite=true")
class TermosTests {

    @Autowired MockMvc http;
    @Autowired UsuarioRepository users;
    @Autowired RegistroConsentimentoRepository registros;
    @Autowired JwtService jwt;

    private static final String INVESTIDOR = """
            {"email":"%s","password":"Senha@123","name":"Bia","segments":["Healthtech"],
            "terms":true,"privacy":true,"dataProcessing":true}
            """;

    /** Cadastra e aprova um investidor; devolve o header Authorization. */
    String investidor(String email) throws Exception {
        http.perform(post("/auth/cadastro/investidor").contentType(MediaType.APPLICATION_JSON)
                .content(INVESTIDOR.formatted(email)))
            .andExpect(status().isCreated());
        Usuario u = users.findByEmail(email).orElseThrow();
        u.setStatus(StatusUsuario.APROVADO);
        users.saveAndFlush(u);
        return "Bearer " + jwt.gerarToken(email, "INVESTIDOR");
    }

    /** Volta a conta para o aceite da versão 1.0, como estavam os usuários antigos. */
    Usuario voltarPara10(String email) {
        Usuario u = users.findByEmail(email).orElseThrow();
        u.setVersaoPoliticaConsentida("1.0");
        u.setDataConsentimento(LocalDateTime.of(2026, 9, 1, 10, 0));
        registros.deleteAll(registros.findByUsuarioIdOrderByAceitoEmAsc(u.getId()));
        return users.saveAndFlush(u);
    }

    @Test
    void textoDaVersao20EhPublico() throws Exception {
        http.perform(get("/politica-privacidade"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("versao").value("2.0"))
            .andExpect(jsonPath("dataVersao").value("2026-11-30"))
            .andExpect(jsonPath("formato").value("markdown"))
            .andExpect(jsonPath("aceiteObrigatorio").value(true))
            .andExpect(jsonPath("conteudo", containsString("Versão 2.0, de 30 de novembro de 2026")))
            .andExpect(jsonPath("conteudo", containsString("CLÁUSULA 7ª. DO PASSAPORTE")))
            .andExpect(jsonPath("conteudo", containsString("ANEXO II. TERMOS DE CONSENTIMENTO")));
    }

    @Test
    void cadastroNovoJaAceitaAVersao20() throws Exception {
        String token = investidor("novo@termos.test");

        http.perform(get("/politica-privacidade/aceite").header("Authorization", token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("versaoAtual").value("2.0"))
            .andExpect(jsonPath("versaoAceita").value("2.0"))
            .andExpect(jsonPath("precisaAceitar").value(false));
        http.perform(get("/perfil").header("Authorization", token)).andExpect(status().isOk());

        Long id = users.findByEmail("novo@termos.test").orElseThrow().getId();
        List<RegistroConsentimento> lista = registros.findByUsuarioIdOrderByAceitoEmAsc(id);
        assertEquals(1, lista.size());
        assertEquals("2.0", lista.get(0).getVersao());
        assertEquals(RegistroConsentimento.Origem.CADASTRO, lista.get(0).getOrigem());
    }

    @Test
    void quemAceitouA10FicaBloqueadoAteAceitarA20() throws Exception {
        String token = investidor("antigo@termos.test");
        Long id = voltarPara10("antigo@termos.test").getId();

        http.perform(get("/perfil").header("Authorization", token))
            .andExpect(status().is(428))
            .andExpect(jsonPath("message", containsString("Termos de Uso")));
        http.perform(get("/timeline").header("Authorization", token)).andExpect(status().is(428));
        http.perform(get("/politica-privacidade/aceite").header("Authorization", token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("versaoAceita").value("1.0"))
            .andExpect(jsonPath("precisaAceitar").value(true));

        // aceitar uma versão que não é a vigente não vale
        http.perform(post("/politica-privacidade/aceite").header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON).content("{\"versao\":\"1.0\"}"))
            .andExpect(status().isConflict());
        http.perform(post("/politica-privacidade/aceite").header("Authorization", token))
            .andExpect(status().isConflict());

        http.perform(post("/politica-privacidade/aceite").header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON).content("{\"versao\":\"2.0\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("versaoAceita").value("2.0"))
            .andExpect(jsonPath("precisaAceitar").value(false));
        http.perform(get("/perfil").header("Authorization", token)).andExpect(status().isOk());

        // a prova do aceite da 1.0 é guardada antes de ser substituída
        List<RegistroConsentimento> lista = registros.findByUsuarioIdOrderByAceitoEmAsc(id);
        assertEquals(List.of("1.0", "2.0"), lista.stream().map(RegistroConsentimento::getVersao).toList());
        assertEquals(RegistroConsentimento.Origem.LEGADO, lista.get(0).getOrigem());
        assertEquals(LocalDateTime.of(2026, 9, 1, 10, 0), lista.get(0).getAceitoEm());
        assertEquals(RegistroConsentimento.Origem.ATUALIZACAO, lista.get(1).getOrigem());

        // aceitar de novo não duplica
        http.perform(post("/politica-privacidade/aceite").header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON).content("{\"versao\":\"2.0\"}"))
            .andExpect(status().isOk());
        assertEquals(2, registros.findByUsuarioIdOrderByAceitoEmAsc(id).size());
    }

    @Test
    void contaSemVersaoRegistradaTambemPrecisaAceitar() throws Exception {
        String token = investidor("semversao@termos.test");
        Usuario u = users.findByEmail("semversao@termos.test").orElseThrow();
        u.setVersaoPoliticaConsentida(null);
        users.saveAndFlush(u);

        http.perform(get("/perfil").header("Authorization", token)).andExpect(status().is(428));
        http.perform(post("/politica-privacidade/aceite").header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON).content("{\"versao\":\"2.0\"}"))
            .andExpect(status().isOk());
        http.perform(get("/perfil").header("Authorization", token)).andExpect(status().isOk());
    }

    @Test
    void loginContinuaFuncionandoEAdminNaoEhBloqueado() throws Exception {
        investidor("login@termos.test");
        voltarPara10("login@termos.test");
        http.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"login@termos.test\",\"password\":\"Senha@123\"}"))
            .andExpect(status().isOk());

        Usuario admin = new Usuario();
        admin.setEmail("admin@termos.test");
        admin.setSenhaHash("x");
        admin.setPapel(Papel.ADMIN);
        admin.setStatus(StatusUsuario.APROVADO);
        users.saveAndFlush(admin);
        http.perform(get("/admin/usuarios").header("Authorization", "Bearer " + jwt.gerarToken("admin@termos.test", "ADMIN")))
            .andExpect(status().isOk());
    }

    @Test
    void aceiteExigeLogin() throws Exception {
        http.perform(get("/politica-privacidade/aceite")).andExpect(status().isUnauthorized());
        http.perform(post("/politica-privacidade/aceite").contentType(MediaType.APPLICATION_JSON)
                .content("{\"versao\":\"2.0\"}"))
            .andExpect(status().isUnauthorized());
    }
}
