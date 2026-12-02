package com.clinica.agenda_exames.service;

import com.clinica.agenda_exames.dto.PacienteRequest;
import com.clinica.agenda_exames.dto.PacienteResponse;
import com.clinica.agenda_exames.exception.ConflitoException;
import com.clinica.agenda_exames.exception.RecursoNaoEncontradoException;
import com.clinica.agenda_exames.exception.RegraNegocioException;
import com.clinica.agenda_exames.model.Paciente;
import com.clinica.agenda_exames.repository.PacienteRepository;
import com.clinica.agenda_exames.util.CpfValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class PacienteService {

    private final PacienteRepository pacienteRepository;

    @Transactional
    public PacienteResponse cadastrar(PacienteRequest request) {
        String cpfLimpo = CpfValidator.limpar(request.getCpf());

        if (!CpfValidator.isValido(cpfLimpo)) {
            throw new RegraNegocioException("CPF inválido.");
        }

        if (request.getDataNascimento().isAfter(LocalDate.now())) {
            throw new RegraNegocioException("A data de nascimento não pode estar no futuro.");
        }

        if (pacienteRepository.existsByCpf(cpfLimpo)) {
            throw new ConflitoException("Já existe paciente com este CPF.");
        }

        Paciente paciente = new Paciente();
        paciente.setNome(request.getNome());
        paciente.setCpf(cpfLimpo);
        paciente.setDataNascimento(request.getDataNascimento());
        paciente.setTelefone(request.getTelefone());
        paciente.setEmail(request.getEmail());

        Paciente salvo = pacienteRepository.save(paciente);
        return new PacienteResponse(salvo);
    }

    @Transactional(readOnly = true)
    public PacienteResponse buscarPorId(Long id) {
        Paciente paciente = pacienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Paciente não encontrado."));
        return new PacienteResponse(paciente);
    }
}