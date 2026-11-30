package com.projeto_pi.Projeto.PI.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Conversa entre dois usuários sem conexão firmada no matching. Começa como solicitação
 * (vai para a caixa "Solicitações" de quem recebe, que aceita ou recusa); aceita, vira uma
 * conversa comum na tela Mensagens.
 */
@Entity
@Table(name = "conversas_diretas",
        uniqueConstraints = @UniqueConstraint(columnNames = {"solicitante_id", "destinatario_id"}))
public class ConversaDireta {

    public enum Status { PENDENTE, ACEITA, RECUSADA }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "solicitante_id", nullable = false)
    private Usuario solicitante;

    @ManyToOne(optional = false)
    @JoinColumn(name = "destinatario_id", nullable = false)
    private Usuario destinatario;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Status status = Status.PENDENTE;

    @Column(name = "criada_em", nullable = false)
    private LocalDateTime criadaEm;

    @Column(name = "respondida_em")
    private LocalDateTime respondidaEm;

    protected ConversaDireta() {
    }

    public ConversaDireta(Usuario solicitante, Usuario destinatario) {
        this.solicitante = solicitante;
        this.destinatario = destinatario;
        this.criadaEm = LocalDateTime.now();
    }

    public void responder(boolean aceitar) {
        this.status = aceitar ? Status.ACEITA : Status.RECUSADA;
        this.respondidaEm = LocalDateTime.now();
    }

    /** O outro participante, visto por {@code usuario}. */
    public Usuario outro(Usuario usuario) {
        return solicitante.getId().equals(usuario.getId()) ? destinatario : solicitante;
    }

    public boolean participa(Usuario usuario) {
        return solicitante.getId().equals(usuario.getId()) || destinatario.getId().equals(usuario.getId());
    }

    public Long getId() { return id; }
    public Usuario getSolicitante() { return solicitante; }
    public Usuario getDestinatario() { return destinatario; }
    public Status getStatus() { return status; }
    public LocalDateTime getCriadaEm() { return criadaEm; }
    public LocalDateTime getRespondidaEm() { return respondidaEm; }
}
