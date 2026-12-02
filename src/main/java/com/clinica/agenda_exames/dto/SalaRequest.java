package com.clinica.agenda_exames.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SalaRequest {

    @NotBlank(message = "Nome da sala é obrigatório")
    private String nome;

    private Boolean ativa;
}