package com.projeto_pi.Projeto.PI;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.projeto_pi.Projeto.PI.entity.StatusUsuario;
import com.projeto_pi.Projeto.PI.entity.Usuario;
import com.projeto_pi.Projeto.PI.matching.geo.FonteCoordenadas;
import com.projeto_pi.Projeto.PI.matching.geo.FonteMunicipio;
import com.projeto_pi.Projeto.PI.matching.geo.Geolocalizacao;
import com.projeto_pi.Projeto.PI.repository.UsuarioRepository;
import com.projeto_pi.Projeto.PI.service.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Optional;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Configurações: tema, mensagens de quem não é conexão e busca por distância (GPS, passaporte e raio).
 * As coordenadas das cidades vêm de um dublê do IBGE (os testes não acessam a internet).
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ConfiguracoesTests {

    @Autowired MockMvc http;
    @Autowired UsuarioRepository users;
    @Autowired JwtService jwt;
    @MockitoBean FonteCoordenadas ibge;
    @MockitoBean FonteMunicipio nominatim;
    final ObjectMapper json = new ObjectMapper();

    static final String INV = "inv@config.test";       // Recife
    static final String INV2 = "inv2@config.test";     // São Paulo
    static final String RECIFE = "recife@config.test";
    static final String CARUARU = "caruaru@config.test"; // ~120 km de Recife
    static final String SAMPA = "sampa@config.test";     // ~2.100 km de Recife

    /** Centros aproximados dos municípios. */
    static final Map<String, double[]> CIDADES = Map.of(
            "PE/recife", new double[]{-8.05, -34.90},
            "PE/olinda", new double[]{-8.01, -34.86},
            "PE/caruaru", new double[]{-8.28, -35.97},
            "SP/sao paulo", new double[]{-23.55, -46.63},
            "SP/campinas", new double[]{-22.91, -47.06});

    String token(String email, String papel) { return "Bearer " + jwt.gerarToken(email, papel); }
    String inv() { return token(INV, "INVESTIDOR"); }
    String inv2() { return token(INV2, "INVESTIDOR"); }
    String recife() { return token(RECIFE, "STARTUP"); }
    String sampa() { return token(SAMPA, "STARTUP"); }
    Usuario user(String email) { return users.findByEmail(email).orElseThrow(); }

    void aprovar(String email) {
        Usuario u = user(email);
        u.setStatus(StatusUsuario.APROVADO);
        users.saveAndFlush(u);
    }

    void investidor(String email, String nome, String cidade, String uf) throws Exception {
        http.perform(post("/auth/cadastro/investidor").contentType(MediaType.APPLICATION_JSON).content("""
            {"email":"%s","password":"Senha@123","name":"%s","segments":["Fintech"],"stages":["Ideação"],
            "city":"%s","state":"%s","terms":true,"privacy":true,"dataProcessing":true}
            """.formatted(email, nome, cidade, uf))).andExpect(status().isCreated());
        aprovar(email);
    }

    void startup(String email, String nome, String cidade, String uf) throws Exception {
        http.perform(post("/auth/cadastro/startup").contentType(MediaType.APPLICATION_JSON).content("""
            {"email":"%s","password":"Senha@123","name":"%s","segment":"Fintech","stage":"Ideação",
            "city":"%s","state":"%s","summary":"Pagamentos","terms":true,"privacy":true,"dataProcessing":true}
            """.formatted(email, nome, cidade, uf))).andExpect(status().isCreated());
        aprovar(email);
    }

    @BeforeEach
    void dados() throws Exception {
        when(ibge.centroDoMunicipio(anyString(), anyString())).thenAnswer(chamada -> {
            double[] c = CIDADES.get(chamada.getArgument(0) + "/" + chamada.getArgument(1));
            return c == null ? Optional.empty() : Optional.of(new FonteCoordenadas.Ponto("0", c[0], c[1]));
        });
        // Geocodificação reversa: pontos perto de Caruaru são Caruaru; o resto (ex.: mar), nada.
        when(nominatim.municipioEm(anyDouble(), anyDouble())).thenAnswer(chamada -> {
            double lat = chamada.getArgument(0), lon = chamada.getArgument(1);
            return Math.abs(lat + 8.28) < 0.1 && Math.abs(lon + 35.97) < 0.1
                    ? Optional.of(new FonteMunicipio.Municipio("Caruaru", "PE")) : Optional.empty();
        });
        investidor(INV, "Ana", "Recife", "PE");
        investidor(INV2, "Bia", "São Paulo", "SP");
        startup(RECIFE, "Recife Pay", "Recife", "PE");
        startup(CARUARU, "Agreste Pay", "Caruaru", "PE");
        startup(SAMPA, "Paulista Pay", "São Paulo", "SP");
    }

    ResultActions salvar(String auth, String corpo) throws Exception {
        return http.perform(put("/configuracoes").header("Authorization", auth)
                .contentType(MediaType.APPLICATION_JSON).content(corpo));
    }

    ResultActions fila() throws Exception {
        return http.perform(get("/matchmaking/investidor").header("Authorization", inv()));
    }

    @Test
    void distanceHelperIsInKilometers() {
        double km = Geolocalizacao.distanciaKm(new Geolocalizacao.Ponto(-8.05, -34.90), new Geolocalizacao.Ponto(-8.28, -35.97));
        assertTrue(km > 110 && km < 130, "Recife–Caruaru deu " + km);
    }

    /* ------------------------------------------------------------ tema e padrões */

    @Test
    void defaultsAndTheme() throws Exception {
        http.perform(get("/configuracoes").header("Authorization", inv()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("theme").value("CLARO"))
            .andExpect(jsonPath("acceptMessagesFromNonConnections").value(false))
            .andExpect(jsonPath("passport.active").value(false))
            .andExpect(jsonPath("gps.active").value(false))
            .andExpect(jsonPath("radiusKm").value(200))
            .andExpect(jsonPath("searchOrigin.source").value("NENHUMA"))
            .andExpect(jsonPath("profileLocation.city").value("Recife"));
        // a startup também tem passaporte e raio
        http.perform(get("/configuracoes").header("Authorization", recife()))
            .andExpect(jsonPath("passport.active").value(false))
            .andExpect(jsonPath("radiusKm").value(200));

        salvar(recife(), "{\"theme\":\"ESCURO\"}").andExpect(status().isOk()).andExpect(jsonPath("theme").value("ESCURO"));
        salvar(recife(), "{\"theme\":\"ROXO\"}").andExpect(status().isBadRequest());
        salvar(inv(), "{\"radiusKm\":5}").andExpect(status().isBadRequest());
        salvar(inv(), "{\"radiusKm\":250}").andExpect(status().isBadRequest());
        salvar(inv(), "{\"gps\":{\"latitude\":120,\"longitude\":0}}").andExpect(status().isBadRequest());
        salvar(inv(), "{\"passport\":{\"active\":true,\"state\":\"PE\"}}").andExpect(status().isBadRequest()); // falta a cidade
        salvar(inv(), "{\"passport\":{\"active\":true,\"state\":\"PE\",\"city\":\"Cidade Inexistente\"}}")
            .andExpect(status().isServiceUnavailable());
    }

    /* ------------------------------------------------------------ raio do investidor */

    @Test
    void gpsAndRadiusFilterTheInvestorQueue() throws Exception {
        // sem GPS nem passaporte: sem filtro
        fila().andExpect(jsonPath("items[*].name", containsInAnyOrder("Recife Pay", "Agreste Pay", "Paulista Pay")));

        salvar(inv(), "{\"gps\":{\"latitude\":-8.0631,\"longitude\":-34.8711}}")
            .andExpect(jsonPath("searchOrigin.source").value("GPS"))
            .andExpect(jsonPath("gps.active").value(true));
        fila().andExpect(jsonPath("items[*].name", containsInAnyOrder("Recife Pay", "Agreste Pay"))); // 200 km

        salvar(inv(), "{\"radiusKm\":50}").andExpect(jsonPath("radiusKm").value(50));
        fila().andExpect(jsonPath("items[*].name", contains("Recife Pay")));

        // a posição do GPS nunca volta pela API
        String resposta = http.perform(get("/configuracoes").header("Authorization", inv()))
                .andReturn().getResponse().getContentAsString();
        assertTrue(!resposta.contains("-8.06") && !resposta.contains("-34.87"), resposta);

        // apagar o GPS volta a não filtrar
        salvar(inv(), "{\"clearGps\":true}").andExpect(jsonPath("searchOrigin.source").value("NENHUMA"));
        fila().andExpect(jsonPath("items", hasSize(3)));
    }

    @Test
    void passportMovesTheSearchOrigin() throws Exception {
        salvar(inv(), "{\"gps\":{\"latitude\":-8.05,\"longitude\":-34.90},\"radiusKm\":200}");
        salvar(inv(), "{\"passport\":{\"active\":true,\"city\":\"Campinas\",\"state\":\"SP\"}}")
            .andExpect(jsonPath("searchOrigin.source").value("PASSAPORTE"))
            .andExpect(jsonPath("searchOrigin.label").value("Campinas - SP"));
        fila().andExpect(jsonPath("items[*].name", contains("Paulista Pay"))); // ~90 km de Campinas

        // desligar o passaporte volta para o GPS
        salvar(inv(), "{\"passport\":{\"active\":false}}").andExpect(jsonPath("searchOrigin.source").value("GPS"));
        fila().andExpect(jsonPath("items[*].name", containsInAnyOrder("Recife Pay", "Agreste Pay")));
    }

    @Test
    void passportByAPointChosenOnTheMap() throws Exception {
        // ponto em Olinda (escolhido no mapa), 50 km: Recife entra, Caruaru não
        salvar(inv(), """
            {"passport":{"active":true,"latitude":-8.01,"longitude":-34.86,"label":"Ponto escolhido no mapa","city":"Olinda","state":"PE"},
             "radiusKm":50}""")
            .andExpect(status().isOk())
            .andExpect(jsonPath("searchOrigin.source").value("PASSAPORTE"))
            .andExpect(jsonPath("searchOrigin.label").value("Olinda - PE")) // com cidade, sempre o nome dela
            .andExpect(jsonPath("passport.latitude").value(-8.01))
            .andExpect(jsonPath("passport.longitude").value(-34.86));
        fila().andExpect(jsonPath("items[*].name", contains("Recife Pay")));
        salvar(inv(), "{\"passport\":{\"active\":true,\"latitude\":-95,\"longitude\":0}}").andExpect(status().isBadRequest());
        salvar(inv(), "{\"passport\":{\"active\":true}}").andExpect(status().isBadRequest());
    }

    @Test
    void pinWithoutCityGetsTheMunicipalityName() throws Exception {
        // pin solto perto de Caruaru: o passaporte mostra o município, não "ponto escolhido no mapa"
        salvar(inv(), "{\"passport\":{\"active\":true,\"latitude\":-8.30,\"longitude\":-35.95,\"label\":\"Ponto escolhido no mapa\"}}")
            .andExpect(jsonPath("searchOrigin.label").value("Caruaru - PE"))
            .andExpect(jsonPath("passport.city").value("Caruaru"))
            .andExpect(jsonPath("passport.state").value("PE"));
        // no mar não há município: fica o texto genérico
        salvar(inv(), "{\"passport\":{\"active\":true,\"latitude\":-8.39,\"longitude\":-32.76,\"label\":\"Ponto escolhido no mapa\"}}")
            .andExpect(jsonPath("searchOrigin.label").value("Ponto escolhido no mapa"))
            .andExpect(jsonPath("passport.city").value(nullValue()));

        http.perform(get("/localidades/municipio").param("latitude", "-8.28").param("longitude", "-35.97").header("Authorization", recife()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("city").value("Caruaru"))
            .andExpect(jsonPath("state").value("PE"));
        http.perform(get("/localidades/municipio").param("latitude", "-8.39").param("longitude", "-32.76").header("Authorization", inv()))
            .andExpect(status().isNotFound());
    }

    @Test
    void cityCenterForTheMapSearch() throws Exception {
        http.perform(get("/localidades/centro").param("cidade", "Natal").param("uf", "PE").header("Authorization", inv()))
            .andExpect(status().isServiceUnavailable()); // Natal não é de PE (o dublê não conhece)
        http.perform(get("/localidades/centro").param("cidade", "Caruaru").param("uf", "PE").header("Authorization", recife()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("latitude").value(-8.28))
            .andExpect(jsonPath("longitude").value(-35.97));
        http.perform(get("/localidades/centro").param("cidade", "Caruaru").param("uf", "XX").header("Authorization", inv()))
            .andExpect(status().isBadRequest());
        int anonimo = http.perform(get("/localidades/centro").param("cidade", "Caruaru").param("uf", "PE"))
                .andReturn().getResponse().getStatus();
        assertTrue(anonimo == 401 || anonimo == 403);
    }

    /* ------------------------------------------------------------ raio da startup */

    @Test
    void startupRadiusFiltersInvestorRequests() throws Exception {
        long perfil = user(RECIFE).getStartup().getId();
        for (String auth : new String[]{inv(), inv2()}) {
            http.perform(post("/matchmaking/investidor/startups/" + perfil + "/decisao").header("Authorization", auth)
                    .contentType(MediaType.APPLICATION_JSON).content("{\"decision\":\"accepted\"}"))
                .andExpect(status().isOk());
        }
        http.perform(get("/matchmaking/startup/pedidos").header("Authorization", recife()))
            .andExpect(jsonPath("$", hasSize(2)));
        salvar(recife(), "{\"gps\":{\"latitude\":-8.05,\"longitude\":-34.90},\"radiusKm\":100}");
        http.perform(get("/matchmaking/startup/pedidos").header("Authorization", recife()))
            .andExpect(jsonPath("$[*].name", contains("Ana")));
        // passaporte da startup para São Paulo: agora só a investidora de lá
        salvar(recife(), "{\"passport\":{\"active\":true,\"city\":\"São Paulo\",\"state\":\"SP\"}}");
        http.perform(get("/matchmaking/startup/pedidos").header("Authorization", recife()))
            .andExpect(jsonPath("$[*].name", contains("Bia")));
    }

    /* ------------------------------------------------------------ mensagens sem conexão */

    ResultActions solicitar(String auth, Usuario para, String texto) throws Exception {
        return http.perform(post("/mensagens-diretas").header("Authorization", auth).contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(Map.of("toUserId", para.getId(), "text", texto))));
    }

    JsonNode corpo(ResultActions r) throws Exception {
        return json.readTree(r.andReturn().getResponse().getContentAsString());
    }

    @Test
    void messageRequestsGoToTheRequestsBoxAndBecomeConversations() throws Exception {
        Usuario destino = user(RECIFE);
        http.perform(get("/mensagens-diretas/contatos/" + destino.getId()).header("Authorization", sampa()))
            .andExpect(jsonPath("acceptsRequests").value(false))
            .andExpect(jsonPath("request").value(nullValue()));
        solicitar(sampa(), destino, "Oi! Vamos trocar experiências?").andExpect(status().isForbidden());

        salvar(recife(), "{\"acceptMessagesFromNonConnections\":true}");
        solicitar(sampa(), destino, "Oi! Vamos trocar experiências?")
            .andExpect(status().isCreated())
            .andExpect(jsonPath("status").value("PENDENTE"))
            .andExpect(jsonPath("mine").value(true));
        solicitar(sampa(), destino, "De novo").andExpect(status().isConflict());

        http.perform(get("/conversas").header("Authorization", recife())).andExpect(jsonPath("$", hasSize(0)));
        String id = corpo(http.perform(get("/mensagens-diretas/solicitacoes").header("Authorization", recife()))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].fromName").value("Paulista Pay"))
                .andExpect(jsonPath("$[0].fromType").value("STARTUP"))
                .andExpect(jsonPath("$[0].text").value("Oi! Vamos trocar experiências?")))
            .get(0).get("id").asText();

        http.perform(post("/mensagens-diretas/solicitacoes/" + id + "/aceitar").header("Authorization", sampa()))
            .andExpect(status().isNotFound());
        String conversa = corpo(http.perform(post("/mensagens-diretas/solicitacoes/" + id + "/aceitar")
                        .header("Authorization", recife()))
                .andExpect(jsonPath("status").value("ACEITA")))
            .get("conversationId").asText();

        http.perform(get("/conversas").header("Authorization", recife()))
            .andExpect(jsonPath("$[0].id").value(conversa))
            .andExpect(jsonPath("$[0].kind").value("DIRETA"))
            .andExpect(jsonPath("$[0].unread").value(1));
        http.perform(post("/conversas/" + conversa + "/mensagens").header("Authorization", recife())
                .contentType(MediaType.APPLICATION_JSON).content("{\"text\":\"Claro, vamos!\"}"))
            .andExpect(status().isCreated());
        http.perform(get("/conversas/" + conversa + "/mensagens").header("Authorization", sampa()))
            .andExpect(jsonPath("$[*].text", contains("Oi! Vamos trocar experiências?", "Claro, vamos!")));
        http.perform(get("/conversas/" + conversa + "/mensagens").header("Authorization", inv()))
            .andExpect(status().isNotFound());
    }

    @Test
    void declinedRequestsCannotBeRepeated() throws Exception {
        Usuario destino = user(INV2);
        salvar(inv2(), "{\"acceptMessagesFromNonConnections\":true}");
        solicitar(inv(), destino, "Coinvestimento?").andExpect(status().isCreated());
        String id = corpo(http.perform(get("/mensagens-diretas/solicitacoes").header("Authorization", inv2()))).get(0).get("id").asText();
        http.perform(post("/mensagens-diretas/solicitacoes/" + id + "/recusar").header("Authorization", inv2()))
            .andExpect(jsonPath("status").value("RECUSADA"));
        solicitar(inv(), destino, "De novo?").andExpect(status().isForbidden());
        solicitar(inv(), user(INV), "eu").andExpect(status().isBadRequest());
    }
}
