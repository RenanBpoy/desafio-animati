package com.clinica.agenda_exames.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.data.domain.Page;

import java.util.List;

@Getter
@AllArgsConstructor
public class PaginaResponse<T> {

    private List<T> conteudo;
    private int pagina;
    private int tamanho;
    private long totalElementos;
    private int totalPaginas;

    public PaginaResponse(Page<T> page) {
        this.conteudo = page.getContent();
        this.pagina = page.getNumber();
        this.tamanho = page.getSize();
        this.totalElementos = page.getTotalElements();
        this.totalPaginas = page.getTotalPages();
    }
}