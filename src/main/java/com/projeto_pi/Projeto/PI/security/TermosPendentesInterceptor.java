package com.projeto_pi.Projeto.PI.security;

import com.projeto_pi.Projeto.PI.config.PoliticaPrivacidadeConfig;
import com.projeto_pi.Projeto.PI.repository.UsuarioRepository;
import com.projeto_pi.Projeto.PI.service.TermosService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.server.ResponseStatusException;

/**
 * Usuário que aceitou uma versão anterior dos termos só volta a usar o sistema depois de aceitar a
 * vigente: até lá, as rotas respondem 428 (Precondition Required) e o front mostra o aviso de
 * atualização. Ficam liberados o login, o texto dos termos e o próprio aceite. Administradores não
 * passam por esta trava.
 */
@Component
public class TermosPendentesInterceptor implements HandlerInterceptor {

    private final UsuarioRepository usuarios;
    private final TermosService termos;
    private final boolean ativo;

    public TermosPendentesInterceptor(UsuarioRepository usuarios, TermosService termos,
                                      @Value("${vertice.termos.exigir-aceite:true}") boolean ativo) {
        this.usuarios = usuarios;
        this.termos = termos;
        this.ativo = ativo;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!ativo || "OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        var autenticacao = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacao == null || !autenticacao.isAuthenticated()
                || autenticacao instanceof AnonymousAuthenticationToken
                || autenticacao.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()))) {
            return true;
        }
        boolean pendente = usuarios.findByEmailIgnoreCase(autenticacao.getName())
                .map(termos::precisaAceitar)
                .orElse(false);
        if (pendente) {
            throw new ResponseStatusException(HttpStatus.PRECONDITION_REQUIRED,
                    "Nossos Termos de Uso e Política de Privacidade mudaram. Aceite a versão "
                            + PoliticaPrivacidadeConfig.VERSAO_ATUAL + " para voltar a usar a Vértice.");
        }
        return true;
    }
}
