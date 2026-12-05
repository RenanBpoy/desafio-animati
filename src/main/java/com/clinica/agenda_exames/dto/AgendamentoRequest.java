package com.clinica.agenda_exames.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AgendamentoRequest {

    @NotNull(message = "Paciente é obrigatório")
    private Long pacienteId;

    @NotNull(message = "Sala é obrigatória")
    private Long salaId;

    @NotNull(message = "Tipo de exame é obrigatório")
    private Long tipoExameId;

    @NotNull(message = "Data e hora de início são obrigatórias")
    private LocalDateTime inicio;
}