package com.clinica.agenda_exames.dto;

import com.clinica.agenda_exames.model.TipoExame;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TipoExameResponse {

    private Long id;
    private String nome;
    private Integer duracaoMinutos;

    public TipoExameResponse(TipoExame tipoExame) {
        this.id = tipoExame.getId();
        this.nome = tipoExame.getNome();
        this.duracaoMinutos = tipoExame.getDuracaoMinutos();
    }
}