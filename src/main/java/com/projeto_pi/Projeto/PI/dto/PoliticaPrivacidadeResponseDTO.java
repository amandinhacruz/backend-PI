package com.projeto_pi.Projeto.PI.dto;

public class PoliticaPrivacidadeResponseDTO {

    private String versao;
    private String dataVersao;
    private String titulo;
    /** Formato de {@link #conteudo}: "markdown" (títulos, listas, tabelas, citações e negrito). */
    private String formato;
    private String conteudo;
    private boolean aceiteObrigatorio;

    public PoliticaPrivacidadeResponseDTO() {
    }

    public PoliticaPrivacidadeResponseDTO(
            String versao,
            String dataVersao,
            String titulo,
            String formato,
            String conteudo,
            boolean aceiteObrigatorio) {

        this.versao = versao;
        this.dataVersao = dataVersao;
        this.titulo = titulo;
        this.formato = formato;
        this.conteudo = conteudo;
        this.aceiteObrigatorio = aceiteObrigatorio;
    }

    public String getVersao() {
        return versao;
    }

    public String getDataVersao() {
        return dataVersao;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getFormato() {
        return formato;
    }

    public String getConteudo() {
        return conteudo;
    }

    public boolean isAceiteObrigatorio() {
        return aceiteObrigatorio;
    }
}
