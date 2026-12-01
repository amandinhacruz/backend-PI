package com.projeto_pi.Projeto.PI.config;

/**
 * Versão vigente do Contrato de Adesão (Termos de Uso, Política de Privacidade e Consentimento LGPD).
 *
 * <p>O texto fica em {@code src/main/resources/termos/contrato-adesao-v{VERSAO_ATUAL}.md}. Para publicar
 * uma nova versão: crie o arquivo da nova versão e troque {@link #VERSAO_ATUAL} e {@link #DATA_VERSAO}.
 * Quem aceitou uma versão anterior passa a ver o aviso de atualização e precisa aceitar de novo.
 */
public final class PoliticaPrivacidadeConfig {

    public static final String VERSAO_ATUAL = "2.0";

    /** Data da versão vigente (AAAA-MM-DD). */
    public static final String DATA_VERSAO = "2026-11-30";

    public static final String TITULO =
            "Vértice - Contrato de Adesão: Termos de Uso, Política de Privacidade e Consentimento LGPD";

    private PoliticaPrivacidadeConfig() {
    }
}
