package com.projeto_pi.Projeto.PI.dto;

import java.time.LocalDateTime;

/**
 * Contratos da página Configurações. theme: CLARO ou ESCURO.
 * A busca por distância vale para os dois portais: o investidor filtra as startups do Matching e a
 * startup filtra os pedidos de investidores, a até {@code radiusKm} do ponto de partida.
 */
public final class ConfiguracoesDTOs {

    private ConfiguracoesDTOs() {
    }

    public record Location(String city, String state) {
    }

    /**
     * Passaporte: ponto escolhido no mapa ({@code latitude}/{@code longitude}), o nome que aparece
     * na tela ({@code label}) e, quando o ponto veio da busca, a cidade e a UF.
     */
    public record Passport(boolean active, String city, String state, String label, Double latitude, Double longitude) {
    }

    /** Centro de um município (cidade escolhida na busca do mapa ou capital do estado). */
    public record Coordinates(double latitude, double longitude) {
    }

    /** GPS compartilhado (a posição em si nunca volta pela API). */
    public record Gps(boolean active, LocalDateTime updatedAt) {
    }

    /**
     * De onde parte a busca: PASSAPORTE (cidade escolhida), GPS (localização atual) ou NENHUMA
     * (sem ponto de partida: não há filtro por distância). {@code label}: texto para a tela.
     */
    public record SearchOrigin(String source, String label) {
    }

    public record Settings(String theme, boolean acceptMessagesFromNonConnections, Passport passport, Gps gps,
                           int radiusKm, SearchOrigin searchOrigin, Location profileLocation) {
    }

    public record GpsRequest(Double latitude, Double longitude) {
    }

    /** Campos nulos não mudam. {@code clearGps}: apaga a localização do GPS guardada. */
    public record SettingsRequest(String theme, Boolean acceptMessagesFromNonConnections, Passport passport,
                                  Integer radiusKm, GpsRequest gps, Boolean clearGps) {
    }
}
