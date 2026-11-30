package com.projeto_pi.Projeto.PI.matching.geo;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Coordenadas pela API pública do IBGE (servicodados.ibge.gov.br), sem baixar nenhum arquivo:
 * 1) lista de municípios da UF (para achar o código pelo nome); 2) metadados da malha do
 * município, que trazem o centroide. Só nomes de municípios são enviados, nunca dados de usuários.
 */
@Component
public class IbgeFonteCoordenadas implements FonteCoordenadas {

    private static final Logger LOG = LoggerFactory.getLogger(IbgeFonteCoordenadas.class);
    private static final String BASE = "https://servicodados.ibge.gov.br/api";

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private final ObjectMapper json = new ObjectMapper();
    /** Municípios por UF (nome normalizado → código), em memória enquanto o servidor roda. */
    private final Map<String, Map<String, String>> codigosPorUf = new ConcurrentHashMap<>();

    @Override
    public Optional<Ponto> centroDoMunicipio(String uf, String nomeNormalizado) {
        try {
            String codigo = codigos(uf).get(nomeNormalizado);
            if (codigo == null) {
                return Optional.empty();
            }
            JsonNode meta = get(BASE + "/v3/malhas/municipios/" + codigo + "/metadados");
            JsonNode centro = (meta.isArray() ? meta.get(0) : meta).path("centroide");
            if (!centro.has("latitude") || !centro.has("longitude")) {
                return Optional.empty();
            }
            return Optional.of(new Ponto(codigo, centro.get("latitude").asDouble(), centro.get("longitude").asDouble()));
        } catch (Exception e) {
            LOG.warn("Não foi possível obter as coordenadas de {}/{} no IBGE: {}", nomeNormalizado, uf, e.getMessage());
            return Optional.empty();
        }
    }

    private Map<String, String> codigos(String uf) throws Exception {
        String chave = uf.toUpperCase(Locale.ROOT);
        Map<String, String> existentes = codigosPorUf.get(chave);
        if (existentes != null) {
            return existentes;
        }
        Map<String, String> mapa = new HashMap<>();
        for (JsonNode m : get(BASE + "/v1/localidades/estados/" + chave + "/municipios")) {
            mapa.put(Geolocalizacao.normalizar(m.path("nome").asText()), m.path("id").asText());
        }
        if (!mapa.isEmpty()) {
            codigosPorUf.put(chave, mapa);
        }
        return mapa;
    }

    private JsonNode get(String url) throws Exception {
        HttpRequest pedido = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(8)).GET().build();
        HttpResponse<String> resposta = http.send(pedido, HttpResponse.BodyHandlers.ofString());
        if (resposta.statusCode() != 200) {
            throw new IllegalStateException("IBGE respondeu " + resposta.statusCode());
        }
        return json.readTree(resposta.body());
    }
}
