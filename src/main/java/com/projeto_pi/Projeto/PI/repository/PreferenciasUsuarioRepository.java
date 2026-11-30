package com.projeto_pi.Projeto.PI.repository;

import com.projeto_pi.Projeto.PI.entity.PreferenciasUsuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PreferenciasUsuarioRepository extends JpaRepository<PreferenciasUsuario, Long> {

    Optional<PreferenciasUsuario> findByUsuarioId(Long usuarioId);

    List<PreferenciasUsuario> findByUsuarioIdIn(Collection<Long> usuarioIds);
}
