package com.clinica.agenda_exames.repository;

import com.clinica.agenda_exames.model.TipoExame;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TipoExameRepository extends JpaRepository<TipoExame, Long> {

    boolean existsByNomeIgnoreCaseAndDuracaoMinutos(String nome, Integer duracaoMinutos);
}