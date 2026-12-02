package com.clinica.agenda_exames.service;

import com.clinica.agenda_exames.dto.TipoExameRequest;
import com.clinica.agenda_exames.dto.TipoExameResponse;
import com.clinica.agenda_exames.exception.RegraNegocioException;
import com.clinica.agenda_exames.model.TipoExame;
import com.clinica.agenda_exames.repository.TipoExameRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.clinica.agenda_exames.exception.ConflitoException;

@Service
@RequiredArgsConstructor
public class TipoExameService {

    private final TipoExameRepository tipoExameRepository;

    @Transactional
    public TipoExameResponse cadastrar(TipoExameRequest request) {
        if (request.getDuracaoMinutos() == null || request.getDuracaoMinutos() <= 0) {
            throw new RegraNegocioException("Duração em minutos deve ser maior que zero.");
        }

        if (tipoExameRepository.existsByNomeIgnoreCaseAndDuracaoMinutos(
                request.getNome(), request.getDuracaoMinutos())) {
            throw new ConflitoException("Já existe um tipo de exame com este nome e duração.");
        }

        TipoExame tipoExame = new TipoExame();
        tipoExame.setNome(request.getNome());
        tipoExame.setDuracaoMinutos(request.getDuracaoMinutos());

        TipoExame salvo = tipoExameRepository.save(tipoExame);
        return new TipoExameResponse(salvo);
    }
}