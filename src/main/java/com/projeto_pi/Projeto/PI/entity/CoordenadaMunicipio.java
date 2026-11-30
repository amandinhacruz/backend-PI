package com.projeto_pi.Projeto.PI.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Ponto central de um município (fonte: API de malhas do IBGE), guardado na primeira consulta para
 * não perguntar de novo. Usado para medir a distância de quem não compartilhou o GPS e para o
 * destino do passaporte. Dado público: não há nada de usuário aqui.
 */
@Entity
@Table(name = "coordenadas_municipio",
        uniqueConstraints = @UniqueConstraint(columnNames = {"uf", "nome_normalizado"}))
public class CoordenadaMunicipio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 2)
    private String uf;

    /** Nome sem acentos e em minúsculas, para a busca. */
    @Column(name = "nome_normalizado", nullable = false, length = 120)
    private String nomeNormalizado;

    @Column(name = "codigo_ibge", length = 10)
    private String codigoIbge;

    private double latitude;
    private double longitude;

    @Column(name = "consultada_em", nullable = false)
    private LocalDateTime consultadaEm;

    protected CoordenadaMunicipio() {
    }

    public CoordenadaMunicipio(String uf, String nomeNormalizado, String codigoIbge, double latitude, double longitude) {
        this.uf = uf;
        this.nomeNormalizado = nomeNormalizado;
        this.codigoIbge = codigoIbge;
        this.latitude = latitude;
        this.longitude = longitude;
        this.consultadaEm = LocalDateTime.now();
    }

    public String getUf() { return uf; }
    public String getNomeNormalizado() { return nomeNormalizado; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
}
