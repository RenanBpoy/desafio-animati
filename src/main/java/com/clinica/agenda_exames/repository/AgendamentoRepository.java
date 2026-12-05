package com.clinica.agenda_exames.repository;

import com.clinica.agenda_exames.model.Agendamento;
import com.clinica.agenda_exames.model.StatusAgendamento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    @Query("""
            SELECT COUNT(a) > 0 FROM Agendamento a
            WHERE a.sala.id = :salaId
              AND a.status <> :statusCancelado
              AND a.inicio < :fim
              AND a.fim > :inicio
            """)
    boolean existeConflitoSala(
            @Param("salaId") Long salaId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim,
            @Param("statusCancelado") StatusAgendamento statusCancelado
    );

    @Query("""
            SELECT COUNT(a) > 0 FROM Agendamento a
            WHERE a.paciente.id = :pacienteId
              AND a.status <> :statusCancelado
              AND a.inicio < :fim
              AND a.fim > :inicio
            """)
    boolean existeConflitoPaciente(
            @Param("pacienteId") Long pacienteId,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim,
            @Param("statusCancelado") StatusAgendamento statusCancelado
    );

    @Query("""
            SELECT a FROM Agendamento a
            WHERE a.inicio >= :inicioDia
              AND a.inicio < :fimDia
              AND (:salaId IS NULL OR a.sala.id = :salaId)
              AND (:status IS NULL OR a.status = :status)
            ORDER BY a.inicio ASC
            """)
    Page<Agendamento> buscarAgendaDoDia(
            @Param("inicioDia") LocalDateTime inicioDia,
            @Param("fimDia") LocalDateTime fimDia,
            @Param("salaId") Long salaId,
            @Param("status") StatusAgendamento status,
            Pageable pageable
    );
}