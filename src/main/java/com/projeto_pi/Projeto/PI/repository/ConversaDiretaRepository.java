package com.projeto_pi.Projeto.PI.repository;

import com.projeto_pi.Projeto.PI.entity.ConversaDireta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ConversaDiretaRepository extends JpaRepository<ConversaDireta, Long> {

    /** Conversa entre os dois, em qualquer direção. */
    @Query("select c from ConversaDireta c where (c.solicitante.id = :a and c.destinatario.id = :b) "
            + "or (c.solicitante.id = :b and c.destinatario.id = :a)")
    Optional<ConversaDireta> entre(@Param("a") Long a, @Param("b") Long b);

    @Query("select c from ConversaDireta c where c.status = com.projeto_pi.Projeto.PI.entity.ConversaDireta.Status.ACEITA "
            + "and (c.solicitante.id = :usuarioId or c.destinatario.id = :usuarioId)")
    List<ConversaDireta> aceitasDo(@Param("usuarioId") Long usuarioId);

    @Query("select c from ConversaDireta c where c.status = com.projeto_pi.Projeto.PI.entity.ConversaDireta.Status.PENDENTE "
            + "and c.destinatario.id = :usuarioId "
            + "and c.solicitante.status = com.projeto_pi.Projeto.PI.entity.StatusUsuario.APROVADO order by c.criadaEm desc")
    List<ConversaDireta> pendentesPara(@Param("usuarioId") Long usuarioId);
}
