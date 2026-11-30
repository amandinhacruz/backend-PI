package com.projeto_pi.Projeto.PI.matching;

import java.util.Locale;
import java.util.Map;

/** Regiões do IBGE por UF (validação de UF e agrupamentos). */
public final class Regioes {

    private Regioes() {
    }

    static final Map<String, String> REGIAO = Map.ofEntries(
            Map.entry("AC", "Norte"), Map.entry("AP", "Norte"), Map.entry("AM", "Norte"), Map.entry("PA", "Norte"),
            Map.entry("RO", "Norte"), Map.entry("RR", "Norte"), Map.entry("TO", "Norte"),
            Map.entry("AL", "Nordeste"), Map.entry("BA", "Nordeste"), Map.entry("CE", "Nordeste"),
            Map.entry("MA", "Nordeste"), Map.entry("PB", "Nordeste"), Map.entry("PE", "Nordeste"),
            Map.entry("PI", "Nordeste"), Map.entry("RN", "Nordeste"), Map.entry("SE", "Nordeste"),
            Map.entry("DF", "Centro-Oeste"), Map.entry("GO", "Centro-Oeste"), Map.entry("MT", "Centro-Oeste"),
            Map.entry("MS", "Centro-Oeste"),
            Map.entry("ES", "Sudeste"), Map.entry("MG", "Sudeste"), Map.entry("RJ", "Sudeste"), Map.entry("SP", "Sudeste"),
            Map.entry("PR", "Sul"), Map.entry("RS", "Sul"), Map.entry("SC", "Sul"));

    public static boolean ufValida(String uf) {
        return uf != null && REGIAO.containsKey(uf.strip().toUpperCase(Locale.ROOT));
    }

    public static String regiao(String uf) {
        return uf == null ? null : REGIAO.get(uf.strip().toUpperCase(Locale.ROOT));
    }
}
