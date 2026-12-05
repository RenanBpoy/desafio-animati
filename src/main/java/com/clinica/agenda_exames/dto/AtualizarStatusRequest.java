package com.clinica.agenda_exames.dto;

import com.clinica.agenda_exames.model.StatusAgendamento;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AtualizarStatusRequest {

    @NotNull(message = "Status é obrigatório")
    private StatusAgendamento status;

    private String motivoCancelamento;
}