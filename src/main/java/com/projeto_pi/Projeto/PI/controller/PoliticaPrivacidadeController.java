package com.projeto_pi.Projeto.PI.controller;

import com.projeto_pi.Projeto.PI.config.PoliticaPrivacidadeConfig;
import com.projeto_pi.Projeto.PI.dto.PoliticaPrivacidadeResponseDTO;
import com.projeto_pi.Projeto.PI.service.TermosService;
import java.security.Principal;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Contrato de Adesão (Termos de Uso, Política de Privacidade e Consentimento LGPD).
 *
 * <ul>
 *   <li>GET /politica-privacidade: texto da versão vigente (público: o cadastro e a página de termos usam).</li>
 *   <li>GET /politica-privacidade/aceite: versão aceita pelo usuário logado e se precisa aceitar a vigente.</li>
 *   <li>POST /politica-privacidade/aceite {"versao": "2.0"}: aceite da versão vigente.</li>
 * </ul>
 */
@RestController
@RequestMapping("/politica-privacidade")
public class PoliticaPrivacidadeController {

    public record AceiteRequest(String versao) {
    }

    private final TermosService termos;

    public PoliticaPrivacidadeController(TermosService termos) {
        this.termos = termos;
    }

    @GetMapping
    public ResponseEntity<PoliticaPrivacidadeResponseDTO> consultar() {
        return ResponseEntity.ok(new PoliticaPrivacidadeResponseDTO(
                PoliticaPrivacidadeConfig.VERSAO_ATUAL,
                PoliticaPrivacidadeConfig.DATA_VERSAO,
                PoliticaPrivacidadeConfig.TITULO,
                "markdown",
                termos.conteudo(),
                true));
    }

    @GetMapping("/aceite")
    public TermosService.Status status(Principal usuario) {
        return termos.status(usuario.getName());
    }

    @PostMapping("/aceite")
    public TermosService.Status aceitar(Principal usuario, @RequestBody(required = false) AceiteRequest corpo) {
        return termos.aceitar(usuario.getName(), corpo == null ? null : corpo.versao());
    }
}
