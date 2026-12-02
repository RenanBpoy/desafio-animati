package com.clinica.agenda_exames.dto;

import com.clinica.agenda_exames.model.Sala;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SalaResponse {

    private Long id;
    private String nome;
    private Boolean ativa;

    public SalaResponse(Sala sala) {
        this.id = sala.getId();
        this.nome = sala.getNome();
        this.ativa = sala.getAtiva();
    }
}