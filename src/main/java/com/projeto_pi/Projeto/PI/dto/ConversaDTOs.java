package com.projeto_pi.Projeto.PI.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Contratos das conversas (RF05) e das reuniões, no formato das telas React. */
public final class ConversaDTOs {

    private ConversaDTOs() {
    }

    /**
     * Uma conversa por conexão firmada ({@code id} = id da conexão, {@code kind} CONEXAO) ou por
     * solicitação de mensagem aceita ({@code id} = "d" + id da conversa, {@code kind} DIRETA).
     * Convite de reunião só existe nas conversas de conexão.
     */
    public record Conversation(String id, Long contactUserId, String name, String role,
                               LastMessage lastMessage, long unread, boolean hasPhoto, String kind) {
    }

    public record LastMessage(String text, String type, LocalDateTime sentAt, boolean mine) {
    }

    /**
     * Reunião vista por um dos participantes.
     * status: PENDENTE, ACEITO, REJEITADO, CANCELADO ou EXPIRADO (convite não respondido até o horário).
     */
    public record Meeting(String id, String connectionId, String contactName, String contactRole,
                          LocalDate date, LocalTime time, int durationMinutes, String subject, String location,
                          String status, boolean organizer, boolean canRespond, boolean canCancel) {
    }

    /** sender: "me", "contact" ou "system" (avisos automáticos de reunião). */
    public record ChatMessage(String id, String sender, String type, String text, LocalDateTime sentAt,
                              boolean read, Meeting meeting) {
    }

    public record SendMessageRequest(String text) {
    }

    public record InviteRequest(LocalDate date, LocalTime time, Integer durationMinutes, String subject,
                                String location) {
    }

    /** decision: "accepted" ou "rejected". */
    public record MeetingDecisionRequest(String decision) {
    }

    /* --------------------------------------------- mensagens de quem não é conexão */

    /**
     * Situação entre o usuário e outra pessoa, para o botão "Enviar mensagem" do perfil.
     * {@code connectionConversationId}: conversa da conexão firmada (nulo se não houver);
     * {@code acceptsRequests}: a pessoa aceita mensagens de quem não é conexão;
     * {@code request}: solicitação existente entre os dois (nula se não houver).
     */
    public record ContactStatus(String connectionConversationId, boolean acceptsRequests, RequestState request) {
    }

    /** status: PENDENTE, ACEITA ou RECUSADA; {@code mine}: fui eu que enviei; {@code conversationId} quando aceita. */
    public record RequestState(String id, String status, boolean mine, String conversationId) {
    }

    /** Solicitação recebida, na caixa "Solicitações". */
    public record MessageRequest(String id, Long fromUserId, String fromName, String fromRole, String fromType,
                                 String fromProfileId, boolean fromHasPhoto, String text, LocalDateTime sentAt) {
    }

    public record NewRequest(Long toUserId, String text) {
    }
}
