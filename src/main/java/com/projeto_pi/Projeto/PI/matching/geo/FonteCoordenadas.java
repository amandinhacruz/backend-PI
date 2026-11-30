package com.projeto_pi.Projeto.PI.matching.geo;

import java.util.Optional;

/** De onde vêm as coordenadas dos municípios (em produção, a API do IBGE; nos testes, um dublê). */
public interface FonteCoordenadas {

    /** Código IBGE e ponto central do município; vazio se não encontrar ou se o serviço falhar. */
    Optional<Ponto> centroDoMunicipio(String uf, String nomeNormalizado);

    record Ponto(String codigoIbge, double latitude, double longitude) {
    }
}
