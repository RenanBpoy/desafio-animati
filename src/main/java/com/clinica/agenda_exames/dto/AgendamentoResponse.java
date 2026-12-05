package com.clinica.agenda_exames.dto;

import com.clinica.agenda_exames.model.Agendamento;
import com.clinica.agenda_exames.model.StatusAgendamento;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class AgendamentoResponse {

    private Long id;
    private PacienteResumo paciente;
    private SalaResumo sala;
    private TipoExameResumo tipoExame;
    private LocalDateTime inicio;
    private LocalDateTime fim;
    private StatusAgendamento status;
    private String motivoCancelamento;

    public AgendamentoResponse(Agendamento agendamento) {
        this.id = agendamento.getId();
        this.paciente = new PacienteResumo(
                agendamento.getPaciente().getId(),
                agendamento.getPaciente().getNome()
        );
        this.sala = new SalaResumo(
                agendamento.getSala().getId(),
                agendamento.getSala().getNome()
        );
        this.tipoExame = new TipoExameResumo(
                agendamento.getTipoExame().getId(),
                agendamento.getTipoExame().getNome(),
                agendamento.getTipoExame().getDuracaoMinutos()
        );
        this.inicio = agendamento.getInicio();
        this.fim = agendamento.getFim();
        this.status = agendamento.getStatus();
        this.motivoCancelamento = agendamento.getMotivoCancelamento();
    }

    @Getter
    @AllArgsConstructor
    public static class PacienteResumo {
        private Long id;
        private String nome;
    }

    @Getter
    @AllArgsConstructor
    public static class SalaResumo {
        private Long id;
        private String nome;
    }

    @Getter
    @AllArgsConstructor
    public static class TipoExameResumo {
        private Long id;
        private String nome;
        private Integer duracaoMinutos;
    }
}