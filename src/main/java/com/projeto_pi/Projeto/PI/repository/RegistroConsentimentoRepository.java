package com.projeto_pi.Projeto.PI.repository;

import com.projeto_pi.Projeto.PI.entity.RegistroConsentimento;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistroConsentimentoRepository extends JpaRepository<RegistroConsentimento, Long> {

    boolean existsByUsuarioIdAndTermoAndVersao(Long usuarioId, String termo, String versao);

    List<RegistroConsentimento> findByUsuarioIdOrderByAceitoEmAsc(Long usuarioId);
}
