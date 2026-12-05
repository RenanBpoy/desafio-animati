package com.clinica.agenda_exames.controller;

import com.clinica.agenda_exames.dto.AgendamentoRequest;
import com.clinica.agenda_exames.dto.AgendamentoResponse;
import com.clinica.agenda_exames.dto.AtualizarStatusRequest;
import com.clinica.agenda_exames.dto.PaginaResponse;
import com.clinica.agenda_exames.model.StatusAgendamento;
import com.clinica.agenda_exames.service.AgendamentoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/agendamentos")
@RequiredArgsConstructor
public class AgendamentoController {

    private final AgendamentoService agendamentoService;

    @PostMapping
    public ResponseEntity<AgendamentoResponse> criar(@Valid @RequestBody AgendamentoRequest request) {
        AgendamentoResponse response = agendamentoService.criar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<AgendamentoResponse> atualizarStatus(
            @PathVariable Long id,
            @Valid @RequestBody AtualizarStatusRequest request
    ) {
        AgendamentoResponse response = agendamentoService.atualizarStatus(id, request);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<PaginaResponse<AgendamentoResponse>> listarAgenda(
            @RequestParam LocalDate data,
            @RequestParam(required = false) Long salaId,
            @RequestParam(required = false) StatusAgendamento status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        PaginaResponse<AgendamentoResponse> response = agendamentoService.listarAgenda(
                data, salaId, status, pageable
        );
        return ResponseEntity.ok(response);
    }
}