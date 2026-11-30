package com.projeto_pi.Projeto.PI.matching.geo;

import com.projeto_pi.Projeto.PI.entity.CoordenadaMunicipio;
import com.projeto_pi.Projeto.PI.repository.CoordenadaMunicipioRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Optional;

/** Coordenadas de municípios (com cache no banco) e distância entre dois pontos. */
@Service
public class Geolocalizacao {

    private static final double RAIO_TERRA_KM = 6371.0;

    private final CoordenadaMunicipioRepository cache;
    private final FonteCoordenadas fonte;

    public Geolocalizacao(CoordenadaMunicipioRepository cache, FonteCoordenadas fonte) {
        this.cache = cache;
        this.fonte = fonte;
    }

    public record Ponto(double latitude, double longitude) {
    }

    /** Centro do município; consulta o IBGE só na primeira vez. Vazio se cidade ou UF faltarem. */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Optional<Ponto> centroDe(String cidade, String uf) {
        String nome = normalizar(cidade);
        String estado = uf == null ? "" : uf.strip().toUpperCase(Locale.ROOT);
        if (nome.isEmpty() || estado.length() != 2) {
            return Optional.empty();
        }
        Optional<CoordenadaMunicipio> guardada = cache.findByUfAndNomeNormalizado(estado, nome);
        if (guardada.isPresent()) {
            return guardada.map(c -> new Ponto(c.getLatitude(), c.getLongitude()));
        }
        Optional<FonteCoordenadas.Ponto> obtida = fonte.centroDoMunicipio(estado, nome);
        obtida.ifPresent(p -> {
            try {
                cache.saveAndFlush(new CoordenadaMunicipio(estado, nome, p.codigoIbge(), p.latitude(), p.longitude()));
            } catch (DataIntegrityViolationException corrida) {
                // outra requisição guardou o mesmo município ao mesmo tempo
            }
        });
        return obtida.map(p -> new Ponto(p.latitude(), p.longitude()));
    }

    /** Distância em linha reta (fórmula de haversine), em km. */
    public static double distanciaKm(Ponto a, Ponto b) {
        double dLat = Math.toRadians(b.latitude() - a.latitude());
        double dLon = Math.toRadians(b.longitude() - a.longitude());
        double h = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(a.latitude())) * Math.cos(Math.toRadians(b.latitude()))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return 2 * RAIO_TERRA_KM * Math.asin(Math.min(1, Math.sqrt(h)));
    }

    public static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String semAcento = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return semAcento.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9 ]", " ").trim().replaceAll("\\s+", " ");
    }
}
