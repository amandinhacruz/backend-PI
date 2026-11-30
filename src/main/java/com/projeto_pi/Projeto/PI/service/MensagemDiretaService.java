package com.projeto_pi.Projeto.PI.service;

import com.projeto_pi.Projeto.PI.dto.ConversaDTOs.ContactStatus;
import com.projeto_pi.Projeto.PI.dto.ConversaDTOs.MessageRequest;
import com.projeto_pi.Projeto.PI.dto.ConversaDTOs.RequestState;
import com.projeto_pi.Projeto.PI.entity.Conexao;
import com.projeto_pi.Projeto.PI.entity.ConversaDireta;
import com.projeto_pi.Projeto.PI.entity.Mensagem;
import com.projeto_pi.Projeto.PI.entity.Papel;
import com.projeto_pi.Projeto.PI.entity.StatusConexao;
import com.projeto_pi.Projeto.PI.entity.StatusUsuario;
import com.projeto_pi.Projeto.PI.entity.Usuario;
import com.projeto_pi.Projeto.PI.repository.ConexaoRepository;
import com.projeto_pi.Projeto.PI.repository.ConversaDiretaRepository;
import com.projeto_pi.Projeto.PI.repository.FotoPerfilRepository;
import com.projeto_pi.Projeto.PI.repository.MensagemRepository;
import com.projeto_pi.Projeto.PI.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Mensagens de quem não é conexão. Só chega a quem ligou "Receber mensagens de perfis sem conexão"
 * (desligado por padrão). A primeira mensagem vira uma solicitação na caixa "Solicitações" de quem
 * recebe: aceita, vira conversa em Mensagens; recusada, a pessoa não pode insistir.
 */
@Service
public class MensagemDiretaService {

    private final UsuarioRepository usuarios;
    private final ConexaoRepository conexoes;
    private final ConversaDiretaRepository diretas;
    private final MensagemRepository mensagens;
    private final FotoPerfilRepository fotos;
    private final ConfiguracoesService configuracoes;
    private final ConversaService conversas;

    public MensagemDiretaService(UsuarioRepository usuarios, ConexaoRepository conexoes, ConversaDiretaRepository diretas,
                                 MensagemRepository mensagens, FotoPerfilRepository fotos,
                                 ConfiguracoesService configuracoes, ConversaService conversas) {
        this.usuarios = usuarios;
        this.conexoes = conexoes;
        this.diretas = diretas;
        this.mensagens = mensagens;
        this.fotos = fotos;
        this.configuracoes = configuracoes;
        this.conversas = conversas;
    }

    /** Situação entre o usuário e outra pessoa (para o botão "Enviar mensagem" no perfil dela). */
    @Transactional(readOnly = true)
    public ContactStatus situacao(String email, Long outroId) {
        Usuario eu = participante(email);
        Usuario outro = destinatario(eu, outroId);
        Optional<Conexao> conexao = conexaoFirmada(eu, outro);
        RequestState pedido = diretas.entre(eu.getId(), outro.getId()).map(c -> estado(c, eu)).orElse(null);
        return new ContactStatus(conexao.map(c -> c.getId().toString()).orElse(null),
                configuracoes.de(outro.getId()).isAceitaMensagensSemConexao(), pedido);
    }

    /** Envia a primeira mensagem (cria a solicitação). */
    @Transactional
    public RequestState solicitar(String email, Long outroId, String texto) {
        Usuario eu = participante(email);
        Usuario outro = destinatario(eu, outroId);
        String limpo = ConversaService.textoValido(texto);
        if (conexaoFirmada(eu, outro).isPresent()) {
            throw erro(HttpStatus.CONFLICT, "Vocês já estão conectados: converse pela tela Mensagens");
        }
        Optional<ConversaDireta> existente = diretas.entre(eu.getId(), outro.getId());
        if (existente.isPresent()) {
            ConversaDireta conversa = existente.get();
            switch (conversa.getStatus()) {
                case ACEITA -> throw erro(HttpStatus.CONFLICT, "Vocês já conversam pela tela Mensagens");
                case RECUSADA -> throw erro(HttpStatus.FORBIDDEN, "Esta pessoa não aceitou sua solicitação de mensagem");
                case PENDENTE -> throw erro(HttpStatus.CONFLICT, conversa.getSolicitante().getId().equals(eu.getId())
                        ? "Sua solicitação ainda está aguardando resposta"
                        : "Esta pessoa já te enviou uma solicitação: responda em Mensagens > Solicitações");
            }
        }
        if (!configuracoes.de(outro.getId()).isAceitaMensagensSemConexao()) {
            throw erro(HttpStatus.FORBIDDEN, "Este perfil só recebe mensagens de conexões");
        }
        ConversaDireta conversa = diretas.save(new ConversaDireta(eu, outro));
        conversas.registrarDireta(conversa, eu, limpo);
        return estado(conversa, eu);
    }

    /** Caixa "Solicitações": pedidos recebidos e ainda sem resposta. */
    @Transactional(readOnly = true)
    public List<MessageRequest> solicitacoes(String email) {
        Usuario eu = participante(email);
        List<ConversaDireta> pendentes = diretas.pendentesPara(eu.getId());
        if (pendentes.isEmpty()) {
            return List.of();
        }
        Map<Long, Mensagem> primeiras = new HashMap<>();
        for (Object[] linha : mensagens.findPrimeirasDiretas(pendentes.stream().map(ConversaDireta::getId).toList())) {
            primeiras.put((Long) linha[0], (Mensagem) linha[1]);
        }
        Set<Long> comFoto = fotos.comFoto(pendentes.stream().map(c -> c.getSolicitante().getId()).toList());
        return pendentes.stream().map(c -> {
            Usuario de = c.getSolicitante();
            Mensagem primeira = primeiras.get(c.getId());
            var autor = TimelineService.autor(de, comFoto);
            return new MessageRequest(c.getId().toString(), de.getId(), autor.name(), autor.role(), autor.type(),
                    autor.profileId(), autor.hasPhoto(), primeira == null ? "" : primeira.getConteudo(),
                    primeira == null ? c.getCriadaEm() : primeira.getDataEnvio());
        }).toList();
    }

    @Transactional
    public RequestState responder(String email, Long conversaId, boolean aceitar) {
        Usuario eu = participante(email);
        ConversaDireta conversa = diretas.findById(conversaId)
                .filter(c -> c.getDestinatario().getId().equals(eu.getId()))
                .orElseThrow(() -> erro(HttpStatus.NOT_FOUND, "Solicitação não encontrada"));
        if (conversa.getStatus() != ConversaDireta.Status.PENDENTE) {
            throw erro(HttpStatus.CONFLICT, "Esta solicitação já foi respondida");
        }
        conversa.responder(aceitar);
        return estado(conversa, eu);
    }

    /* ============================================================ apoio */

    private RequestState estado(ConversaDireta c, Usuario eu) {
        return new RequestState(c.getId().toString(), c.getStatus().name(), c.getSolicitante().getId().equals(eu.getId()),
                c.getStatus() == ConversaDireta.Status.ACEITA ? ConversaService.PREFIXO_DIRETA + c.getId() : null);
    }

    /** Conexão firmada entre um investidor e uma startup (só existe entre os dois papéis). */
    private Optional<Conexao> conexaoFirmada(Usuario a, Usuario b) {
        Usuario investidor = a.getPapel() == Papel.INVESTIDOR ? a : b.getPapel() == Papel.INVESTIDOR ? b : null;
        Usuario startup = a.getPapel() == Papel.STARTUP ? a : b.getPapel() == Papel.STARTUP ? b : null;
        if (investidor == null || startup == null) {
            return Optional.empty();
        }
        return conexoes.findPar(investidor.getId(), startup.getId()).filter(c -> c.getStatus() == StatusConexao.FIRMADA);
    }

    private Usuario destinatario(Usuario eu, Long outroId) {
        Usuario outro = usuarios.findById(outroId == null ? -1L : outroId)
                .filter(u -> u.getStatus() == StatusUsuario.APROVADO)
                .filter(u -> u.getPapel() == Papel.INVESTIDOR || u.getPapel() == Papel.STARTUP)
                .orElseThrow(() -> erro(HttpStatus.NOT_FOUND, "Perfil não encontrado"));
        if (outro.getId().equals(eu.getId())) {
            throw erro(HttpStatus.BAD_REQUEST, "Você não pode enviar mensagem para si mesmo");
        }
        return outro;
    }

    private Usuario participante(String email) {
        Usuario usuario = usuarios.findByEmailIgnoreCase(email == null ? "" : email)
                .orElseThrow(() -> erro(HttpStatus.FORBIDDEN, "Acesso não permitido"));
        if (usuario.getStatus() != StatusUsuario.APROVADO
                || (usuario.getPapel() != Papel.INVESTIDOR && usuario.getPapel() != Papel.STARTUP)) {
            throw erro(HttpStatus.FORBIDDEN, "Acesso não permitido");
        }
        return usuario;
    }

    private static ResponseStatusException erro(HttpStatus status, String mensagem) {
        return new ResponseStatusException(status, mensagem);
    }
}
