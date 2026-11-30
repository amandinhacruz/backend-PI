package com.projeto_pi.Projeto.PI.controller;

import com.projeto_pi.Projeto.PI.dto.ConversaDTOs.ContactStatus;
import com.projeto_pi.Projeto.PI.dto.ConversaDTOs.MessageRequest;
import com.projeto_pi.Projeto.PI.dto.ConversaDTOs.NewRequest;
import com.projeto_pi.Projeto.PI.dto.ConversaDTOs.RequestState;
import com.projeto_pi.Projeto.PI.service.MensagemDiretaService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

/** Mensagens de quem não é conexão (solicitações). Acesso: STARTUP e INVESTIDOR (SecurityConfig). */
@RestController
public class MensagemDiretaController {

    private final MensagemDiretaService service;

    public MensagemDiretaController(MensagemDiretaService service) {
        this.service = service;
    }

    /** Situação com o usuário {@code usuarioId}: conexão, se aceita solicitações e solicitação existente. */
    @GetMapping("/mensagens-diretas/contatos/{usuarioId}")
    public ContactStatus situacao(@PathVariable Long usuarioId, Principal usuario) {
        return service.situacao(usuario.getName(), usuarioId);
    }

    @PostMapping("/mensagens-diretas")
    @ResponseStatus(HttpStatus.CREATED)
    public RequestState solicitar(@RequestBody NewRequest corpo, Principal usuario) {
        return service.solicitar(usuario.getName(), corpo == null ? null : corpo.toUserId(), corpo == null ? null : corpo.text());
    }

    @GetMapping("/mensagens-diretas/solicitacoes")
    public List<MessageRequest> solicitacoes(Principal usuario) {
        return service.solicitacoes(usuario.getName());
    }

    @PostMapping("/mensagens-diretas/solicitacoes/{id}/aceitar")
    public RequestState aceitar(@PathVariable Long id, Principal usuario) {
        return service.responder(usuario.getName(), id, true);
    }

    @PostMapping("/mensagens-diretas/solicitacoes/{id}/recusar")
    public RequestState recusar(@PathVariable Long id, Principal usuario) {
        return service.responder(usuario.getName(), id, false);
    }
}
