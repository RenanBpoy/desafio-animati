package com.clinica.agenda_exames.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class ErroResponse {

    private int status;
    private String mensagem;
    private List<String> detalhes;

    public ErroResponse(int status, String mensagem) {
        this(status, mensagem, List.of());
    }
}