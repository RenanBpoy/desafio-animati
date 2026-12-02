package com.clinica.agenda_exames.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TipoExameRequest {

    @NotBlank(message = "Nome do tipo de exame é obrigatório")
    private String nome;

    @NotNull(message = "Duração em minutos é obrigatória")
    @Positive(message = "Duração em minutos deve ser maior que zero")
    private Integer duracaoMinutos;
}