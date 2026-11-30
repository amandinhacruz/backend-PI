package com.projeto_pi.Projeto.PI.controller;

import com.projeto_pi.Projeto.PI.dto.ConfiguracoesDTOs.Coordinates;
import com.projeto_pi.Projeto.PI.dto.ConfiguracoesDTOs.Location;
import com.projeto_pi.Projeto.PI.dto.ConfiguracoesDTOs.Settings;
import com.projeto_pi.Projeto.PI.dto.ConfiguracoesDTOs.SettingsRequest;
import com.projeto_pi.Projeto.PI.service.ConfiguracoesService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

/** Configurações da conta. Acesso: STARTUP e INVESTIDOR (SecurityConfig). */
@RestController
public class ConfiguracoesController {

    private final ConfiguracoesService service;

    public ConfiguracoesController(ConfiguracoesService service) {
        this.service = service;
    }

    @GetMapping("/configuracoes")
    public Settings ler(Principal usuario) {
        return service.ler(usuario.getName());
    }

    /** Centro de um município (busca do mapa do passaporte). */
    @GetMapping("/localidades/centro")
    public Coordinates centro(@RequestParam String cidade, @RequestParam String uf, Principal usuario) {
        var ponto = service.centroDoMunicipio(usuario.getName(), cidade, uf);
        return new Coordinates(ponto.latitude(), ponto.longitude());
    }

    /** Município de um ponto do mapa (pin do passaporte); 404 no mar ou fora do Brasil. */
    @GetMapping("/localidades/municipio")
    public ResponseEntity<Location> municipio(@RequestParam double latitude, @RequestParam double longitude, Principal usuario) {
        return service.municipioDoPonto(usuario.getName(), latitude, longitude)
                .map(m -> ResponseEntity.ok(new Location(m.cidade(), m.uf())))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /** Atualiza só os campos enviados. */
    @PutMapping("/configuracoes")
    public Settings salvar(@RequestBody SettingsRequest corpo, Principal usuario) {
        return service.salvar(usuario.getName(), corpo);
    }
}
