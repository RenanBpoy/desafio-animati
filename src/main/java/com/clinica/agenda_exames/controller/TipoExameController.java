package com.clinica.agenda_exames.controller;

import com.clinica.agenda_exames.dto.TipoExameRequest;
import com.clinica.agenda_exames.dto.TipoExameResponse;
import com.clinica.agenda_exames.service.TipoExameService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/tipos-exame")
@RequiredArgsConstructor
public class TipoExameController {

    private final TipoExameService tipoExameService;

    @PostMapping
    public ResponseEntity<TipoExameResponse> cadastrar(@Valid @RequestBody TipoExameRequest request) {
        TipoExameResponse response = tipoExameService.cadastrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}