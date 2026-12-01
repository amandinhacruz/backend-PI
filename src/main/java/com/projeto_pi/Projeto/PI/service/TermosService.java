package com.projeto_pi.Projeto.PI.service;

import com.projeto_pi.Projeto.PI.config.PoliticaPrivacidadeConfig;
import com.projeto_pi.Projeto.PI.entity.Papel;
import com.projeto_pi.Projeto.PI.entity.RegistroConsentimento;
import com.projeto_pi.Projeto.PI.entity.RegistroConsentimento.Origem;
import com.projeto_pi.Projeto.PI.entity.Usuario;
import com.projeto_pi.Projeto.PI.matching.ia.VersaoPolitica;
import com.projeto_pi.Projeto.PI.repository.RegistroConsentimentoRepository;
import com.projeto_pi.Projeto.PI.repository.UsuarioRepository;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Texto vigente do Contrato de Adesão e aceite dos termos (cadastro e atualização de versão). */
@Service
public class TermosService {

    /** Termo A: Contrato de Adesão + exibição do perfil (obrigatório). */
    public static final String TERMO_A = "A";

    public record Status(String versaoAtual, String dataVersao, String versaoAceita,
                         LocalDateTime aceitoEm, boolean precisaAceitar) {
    }

    private final UsuarioRepository usuarios;
    private final RegistroConsentimentoRepository registros;
    private final String conteudo;

    public TermosService(UsuarioRepository usuarios, RegistroConsentimentoRepository registros) {
        this.usuarios = usuarios;
        this.registros = registros;
        this.conteudo = carregar(PoliticaPrivacidadeConfig.VERSAO_ATUAL);
    }

    /** Texto da versão vigente, em Markdown simples (títulos, listas, tabelas, citações e negrito). */
    public String conteudo() {
        return conteudo;
    }

    /** O usuário precisa aceitar a versão vigente antes de continuar usando a plataforma? */
    public boolean precisaAceitar(Usuario usuario) {
        return usuario.getPapel() != Papel.ADMIN
                && !VersaoPolitica.atende(usuario.getVersaoPoliticaConsentida(), PoliticaPrivacidadeConfig.VERSAO_ATUAL);
    }

    @Transactional(readOnly = true)
    public Status status(String email) {
        return status(usuario(email));
    }

    /**
     * Aceite da versão vigente pela tela de atualização. A versão enviada precisa ser a vigente: se o
     * texto mudou depois que a tela foi aberta, o usuário precisa ler a versão nova.
     */
    @Transactional
    public Status aceitar(String email, String versao) {
        Usuario usuario = usuario(email);
        if (versao == null || !PoliticaPrivacidadeConfig.VERSAO_ATUAL.equals(versao.trim())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Os termos foram atualizados para a versão " + PoliticaPrivacidadeConfig.VERSAO_ATUAL
                            + ". Leia a versão nova antes de aceitar.");
        }
        if (!precisaAceitar(usuario)) {
            return status(usuario);
        }
        guardarAceiteAnterior(usuario);
        registrar(usuario, Origem.ATUALIZACAO);
        return status(usuarios.save(usuario));
    }

    /** Aceite feito no cadastro (o usuário já precisa estar salvo, com id). */
    @Transactional
    public void registrarCadastro(Usuario usuario) {
        registrar(usuario, Origem.CADASTRO);
    }

    private void registrar(Usuario usuario, Origem origem) {
        LocalDateTime agora = LocalDateTime.now();
        usuario.setConsentiuEm(true);
        usuario.setDataConsentimento(agora);
        usuario.setVersaoPoliticaConsentida(PoliticaPrivacidadeConfig.VERSAO_ATUAL);
        if (usuario.getId() != null) {
            registros.save(new RegistroConsentimento(usuario.getId(), TERMO_A,
                    PoliticaPrivacidadeConfig.VERSAO_ATUAL, agora, origem));
        }
    }

    /** Antes de substituir o aceite antigo na conta, guarda a prova dele (cláusula 14.5). */
    private void guardarAceiteAnterior(Usuario usuario) {
        String anterior = usuario.getVersaoPoliticaConsentida();
        if (anterior == null || anterior.isBlank() || usuario.getDataConsentimento() == null
                || registros.existsByUsuarioIdAndTermoAndVersao(usuario.getId(), TERMO_A, anterior)) {
            return;
        }
        registros.save(new RegistroConsentimento(usuario.getId(), TERMO_A, anterior,
                usuario.getDataConsentimento(), Origem.LEGADO));
    }

    private Status status(Usuario usuario) {
        return new Status(PoliticaPrivacidadeConfig.VERSAO_ATUAL, PoliticaPrivacidadeConfig.DATA_VERSAO,
                usuario.getVersaoPoliticaConsentida(), usuario.getDataConsentimento(), precisaAceitar(usuario));
    }

    private Usuario usuario(String email) {
        return usuarios.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sessão inválida."));
    }

    private static String carregar(String versao) {
        var arquivo = new ClassPathResource("termos/contrato-adesao-v" + versao + ".md");
        try (InputStream entrada = arquivo.getInputStream()) {
            return new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException erro) {
            throw new UncheckedIOException("Texto dos termos da versão " + versao + " não encontrado", erro);
        }
    }
}
