package com.projeto_pi.Projeto.PI.matching.geo;

import java.util.Optional;

/** Qual município fica num ponto do mapa (em produção, o Nominatim do OpenStreetMap; nos testes, um dublê). */
public interface FonteMunicipio {

    /** Município e UF do ponto; vazio no mar, fora do Brasil ou se o serviço falhar. */
    Optional<Municipio> municipioEm(double latitude, double longitude);

    record Municipio(String cidade, String uf) {
    }
}
