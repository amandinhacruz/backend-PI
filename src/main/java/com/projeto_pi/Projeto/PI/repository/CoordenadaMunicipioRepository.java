package com.projeto_pi.Projeto.PI.repository;

import com.projeto_pi.Projeto.PI.entity.CoordenadaMunicipio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CoordenadaMunicipioRepository extends JpaRepository<CoordenadaMunicipio, Long> {

    Optional<CoordenadaMunicipio> findByUfAndNomeNormalizado(String uf, String nomeNormalizado);
}
