package com.projeto_pi.Projeto.PI.entity;

import com.projeto_pi.Projeto.PI.config.BigDecimalCriptografadoConverter;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Configurações da conta: tema, se aceita mensagens de quem não é conexão e a busca por distância
 * (GPS, passaporte e raio). Numa tabela própria para não pesar no carregamento do usuário.
 *
 * A posição do GPS é guardada arredondada (~1 km) e criptografada, e nunca é mostrada a outras pessoas:
 * só entra no cálculo de distância.
 */
@Entity
@Table(name = "preferencias_usuario")
public class PreferenciasUsuario {

    public enum Tema { CLARO, ESCURO }

    /** Mantido só por compatibilidade com bancos que já têm a coluna (o raio em km substituiu). */
    public enum Alcance { BRASIL, REGIAO, ESTADO }

    public static final int RAIO_MINIMO = 10;
    public static final int RAIO_MAXIMO = 200;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false, unique = true)
    private Long usuarioId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Tema tema = Tema.CLARO;

    /** Desligado por padrão: só conexões mandam mensagem. */
    @Column(name = "aceita_mensagens_sem_conexao", nullable = false)
    private boolean aceitaMensagensSemConexao;

    /* --------------------------------------------- GPS (com permissão do navegador) */
    @Convert(converter = BigDecimalCriptografadoConverter.class) @Column(name = "gps_latitude", columnDefinition = "TEXT")
    private BigDecimal gpsLatitude;
    @Convert(converter = BigDecimalCriptografadoConverter.class) @Column(name = "gps_longitude", columnDefinition = "TEXT")
    private BigDecimal gpsLongitude;
    @Column(name = "gps_atualizado_em")
    private LocalDateTime gpsAtualizadoEm;

    /* --------------------------------------------- passaporte */
    @Column(name = "passaporte_ativo", nullable = false)
    private boolean passaporteAtivo;
    @Column(name = "passaporte_uf", length = 2)
    private String passaporteUf;
    @Column(name = "passaporte_cidade", length = 120)
    private String passaporteCidade;
    @Column(name = "passaporte_latitude")
    private Double passaporteLatitude;
    @Column(name = "passaporte_longitude")
    private Double passaporteLongitude;
    /** Como o ponto aparece na tela (ex.: "Natal - RN" ou "Ponto escolhido no mapa"). */
    @Column(name = "passaporte_rotulo", length = 160)
    private String passaporteRotulo;

    /** Distância máxima, em km, a partir do passaporte ou do GPS. */
    @Column(name = "raio_km")
    private Integer raioKm;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Alcance alcance = Alcance.BRASIL;

    @Column(name = "atualizada_em", nullable = false)
    private LocalDateTime atualizadaEm;

    protected PreferenciasUsuario() {
    }

    public PreferenciasUsuario(Long usuarioId) {
        this.usuarioId = usuarioId;
        this.atualizadaEm = LocalDateTime.now();
    }

    /** Valores padrão para quem nunca abriu as configurações (não é gravado). */
    public static PreferenciasUsuario padrao(Long usuarioId) {
        return new PreferenciasUsuario(usuarioId);
    }

    public boolean temGps() { return gpsLatitude != null && gpsLongitude != null; }
    public boolean passaporteComCoordenadas() {
        return passaporteAtivo && passaporteLatitude != null && passaporteLongitude != null;
    }
    public int raioEfetivo() {
        return raioKm == null ? RAIO_MAXIMO : Math.max(RAIO_MINIMO, Math.min(RAIO_MAXIMO, raioKm));
    }

    public Long getId() { return id; }
    public Long getUsuarioId() { return usuarioId; }
    public Tema getTema() { return tema; }
    public void setTema(Tema v) { tema = v; }
    public boolean isAceitaMensagensSemConexao() { return aceitaMensagensSemConexao; }
    public void setAceitaMensagensSemConexao(boolean v) { aceitaMensagensSemConexao = v; }
    public BigDecimal getGpsLatitude() { return gpsLatitude; }
    public BigDecimal getGpsLongitude() { return gpsLongitude; }
    public LocalDateTime getGpsAtualizadoEm() { return gpsAtualizadoEm; }
    public void definirGps(BigDecimal latitude, BigDecimal longitude) {
        gpsLatitude = latitude;
        gpsLongitude = longitude;
        gpsAtualizadoEm = latitude == null ? null : LocalDateTime.now();
    }
    public boolean isPassaporteAtivo() { return passaporteAtivo; }
    public void setPassaporteAtivo(boolean v) { passaporteAtivo = v; }
    public String getPassaporteUf() { return passaporteUf; }
    public String getPassaporteCidade() { return passaporteCidade; }
    public Double getPassaporteLatitude() { return passaporteLatitude; }
    public Double getPassaporteLongitude() { return passaporteLongitude; }
    public String getPassaporteRotulo() { return passaporteRotulo; }
    public void definirPassaporte(String cidade, String uf, double latitude, double longitude, String rotulo) {
        passaporteCidade = cidade;
        passaporteUf = uf;
        passaporteLatitude = latitude;
        passaporteLongitude = longitude;
        passaporteRotulo = rotulo;
    }
    public Integer getRaioKm() { return raioKm; }
    public void setRaioKm(Integer v) { raioKm = v; }
    public LocalDateTime getAtualizadaEm() { return atualizadaEm; }
    public void tocar() { atualizadaEm = LocalDateTime.now(); }
}
