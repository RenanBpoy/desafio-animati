package com.clinica.agenda_exames.service;

import com.clinica.agenda_exames.dto.SalaRequest;
import com.clinica.agenda_exames.dto.SalaResponse;
import com.clinica.agenda_exames.exception.ConflitoException;
import com.clinica.agenda_exames.model.Sala;
import com.clinica.agenda_exames.repository.SalaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SalaService {

    private final SalaRepository salaRepository;

    @Transactional
    public SalaResponse cadastrar(SalaRequest request) {
        if (salaRepository.existsByNomeIgnoreCase(request.getNome())) {
            throw new ConflitoException("Já existe uma sala com este nome.");
        }

        Sala sala = new Sala();
        sala.setNome(request.getNome());
        sala.setAtiva(request.getAtiva() != null ? request.getAtiva() : true);

        Sala salva = salaRepository.save(sala);
        return new SalaResponse(salva);
    }

    @Transactional(readOnly = true)
    public List<SalaResponse> listar() {
        return salaRepository.findAll().stream()
                .map(sala -> new SalaResponse(sala))
                .toList();
    }
}