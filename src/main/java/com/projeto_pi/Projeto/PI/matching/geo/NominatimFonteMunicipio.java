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
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Município de um ponto pelo Nominatim (geocodificação reversa do OpenStreetMap, o mesmo projeto dos
 * mapas). Só a coordenada é enviada. A política de uso pede no máximo 1 consulta por segundo e um
 * User-Agent identificando a aplicação: as consultas são espaçadas e o resultado fica em memória
 * (por ponto arredondado a ~100 m).
 */
@Component
public class NominatimFonteMunicipio implements FonteMunicipio {

    private static final Logger LOG = LoggerFactory.getLogger(NominatimFonteMunicipio.class);
    private static final String URL = "https://nominatim.openstreetmap.org/reverse?format=jsonv2&zoom=10&addressdetails=1"
            + "&accept-language=pt-BR&lat=%s&lon=%s";
    private static final long INTERVALO_MS = 1100;

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private final ObjectMapper json = new ObjectMapper();
    private final Map<String, Optional<Municipio>> cache = new ConcurrentHashMap<>();
    private long ultimaConsulta;

    @Override
    public Optional<Municipio> municipioEm(double latitude, double longitude) {
        String chave = String.format(Locale.ROOT, "%.3f,%.3f", latitude, longitude);
        Optional<Municipio> guardado = cache.get(chave);
        if (guardado != null) {
            return guardado;
        }
        Optional<Municipio> achado = consultar(latitude, longitude);
        cache.put(chave, achado);
        return achado;
    }

    private synchronized Optional<Municipio> consultar(double latitude, double longitude) {
        try {
            long espera = ultimaConsulta + INTERVALO_MS - System.currentTimeMillis();
            if (espera > 0) {
                Thread.sleep(espera);
            }
            ultimaConsulta = System.currentTimeMillis();
            HttpRequest pedido = HttpRequest.newBuilder(URI.create(String.format(Locale.ROOT, URL, latitude, longitude)))
                    .header("User-Agent", "Vertice-PI/1.0 (projeto academico)")
                    .timeout(Duration.ofSeconds(8)).GET().build();
            HttpResponse<String> resposta = http.send(pedido, HttpResponse.BodyHandlers.ofString());
            if (resposta.statusCode() != 200) {
                return Optional.empty();
            }
            JsonNode endereco = json.readTree(resposta.body()).path("address");
            if (!"br".equals(endereco.path("country_code").asText())) {
                return Optional.empty(); // mar ou fora do Brasil
            }
            String cidade = primeiro(endereco, "municipality", "city", "town", "village");
            String iso = endereco.path("ISO3166-2-lvl4").asText(""); // "BR-PE"
            String uf = iso.startsWith("BR-") ? iso.substring(3) : null;
            return cidade == null || uf == null ? Optional.empty() : Optional.of(new Municipio(cidade, uf));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Optional.empty();
        } catch (Exception e) {
            LOG.warn("Não foi possível identificar o município do ponto {},{}: {}", latitude, longitude, e.getMessage());
            return Optional.empty();
        }
    }

    private static String primeiro(JsonNode no, String... campos) {
        for (String campo : campos) {
            String valor = no.path(campo).asText("");
            if (!valor.isBlank()) {
                return valor;
            }
        }
        return null;
    }
}
