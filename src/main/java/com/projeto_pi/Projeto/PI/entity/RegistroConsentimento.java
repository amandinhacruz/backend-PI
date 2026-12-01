package com.projeto_pi.Projeto.PI.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Prova do consentimento (cláusula 14.5 do Contrato de Adesão): quem aceitou, qual termo, qual versão e
 * quando. Um registro por aceite; nada é sobrescrito.
 *
 * <p>Guarda só o id do usuário (sem chave estrangeira) porque o registro é mantido por 5 anos mesmo
 * depois da exclusão da conta (cláusula 12.1).
 */
@Entity
@Table(name = "registros_consentimento",
        indexes = @Index(name = "idx_consentimento_usuario", columnList = "usuario_id"))
public class RegistroConsentimento {

    /** De onde veio o aceite. */
    public enum Origem {
        /** Caixa marcada na última etapa do cadastro. */
        CADASTRO,
        /** Tela de atualização dos termos (aviso de nova versão). */
        ATUALIZACAO,
        /** Aceite de versão anterior, copiado da conta antes de ser substituído. */
        LEGADO
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    /** "A" = Contrato de Adesão com o Termo A (exibição do perfil). */
    @Column(nullable = false, length = 4)
    private String termo;

    @Column(nullable = false, length = 20)
    private String versao;

    @Column(name = "aceito_em", nullable = false)
    private LocalDateTime aceitoEm;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Origem origem;

    protected RegistroConsentimento() {
    }

    public RegistroConsentimento(Long usuarioId, String termo, String versao, LocalDateTime aceitoEm, Origem origem) {
        this.usuarioId = usuarioId;
        this.termo = termo;
        this.versao = versao;
        this.aceitoEm = aceitoEm;
        this.origem = origem;
    }

    public Long getId() { return id; }
    public Long getUsuarioId() { return usuarioId; }
    public String getTermo() { return termo; }
    public String getVersao() { return versao; }
    public LocalDateTime getAceitoEm() { return aceitoEm; }
    public Origem getOrigem() { return origem; }
}
