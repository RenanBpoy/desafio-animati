package com.clinica.agenda_exames.service;

import com.clinica.agenda_exames.dto.AgendamentoRequest;
import com.clinica.agenda_exames.dto.AgendamentoResponse;
import com.clinica.agenda_exames.exception.ConflitoException;
import com.clinica.agenda_exames.exception.RecursoNaoEncontradoException;
import com.clinica.agenda_exames.exception.RegraNegocioException;
import com.clinica.agenda_exames.model.Agendamento;
import com.clinica.agenda_exames.model.Paciente;
import com.clinica.agenda_exames.model.Sala;
import com.clinica.agenda_exames.model.StatusAgendamento;
import com.clinica.agenda_exames.model.TipoExame;
import com.clinica.agenda_exames.repository.AgendamentoRepository;
import com.clinica.agenda_exames.repository.PacienteRepository;
import com.clinica.agenda_exames.repository.SalaRepository;
import com.clinica.agenda_exames.repository.TipoExameRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.clinica.agenda_exames.dto.AtualizarStatusRequest;
import com.clinica.agenda_exames.dto.PaginaResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.time.LocalDate;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AgendamentoService {

    private final AgendamentoRepository agendamentoRepository;
    private final PacienteRepository pacienteRepository;
    private final SalaRepository salaRepository;
    private final TipoExameRepository tipoExameRepository;

    @Transactional
    public AgendamentoResponse criar(AgendamentoRequest request) {
        if (request.getInicio().isBefore(LocalDateTime.now())) {
            throw new RegraNegocioException("Não é permitido agendar no passado.");
        }

        Paciente paciente = pacienteRepository.findById(request.getPacienteId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Paciente não encontrado."));

        Sala sala = salaRepository.findById(request.getSalaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Sala não encontrada."));

        TipoExame tipoExame = tipoExameRepository.findById(request.getTipoExameId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tipo de exame não encontrado."));

        if (!Boolean.TRUE.equals(sala.getAtiva())) {
            throw new RegraNegocioException("A sala " + sala.getNome() + " está inativa.");
        }

        LocalDateTime inicio = request.getInicio();
        LocalDateTime fim = inicio.plusMinutes(tipoExame.getDuracaoMinutos());

        if (agendamentoRepository.existeConflitoSala(sala.getId(), inicio, fim, StatusAgendamento.CANCELADO)) {
            throw new ConflitoException("A sala " + sala.getNome() + " já possui um agendamento neste horário.");
        }

        if (agendamentoRepository.existeConflitoPaciente(paciente.getId(), inicio, fim, StatusAgendamento.CANCELADO)) {
            throw new ConflitoException("O paciente já possui um agendamento neste horário.");
        }

        Agendamento agendamento = new Agendamento();
        agendamento.setPaciente(paciente);
        agendamento.setSala(sala);
        agendamento.setTipoExame(tipoExame);
        agendamento.setInicio(inicio);
        agendamento.setFim(fim);
        agendamento.setStatus(StatusAgendamento.AGENDADO);

        Agendamento salvo = agendamentoRepository.save(agendamento);
        return new AgendamentoResponse(salvo);
    }

    @Transactional
    public AgendamentoResponse atualizarStatus(Long id, AtualizarStatusRequest request) {
        Agendamento agendamento = agendamentoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Agendamento não encontrado."));

        StatusAgendamento statusAtual = agendamento.getStatus();
        StatusAgendamento novoStatus = request.getStatus();

        validarTransicaoStatus(statusAtual, novoStatus);

        if (novoStatus == StatusAgendamento.CANCELADO) {
            if (request.getMotivoCancelamento() == null || request.getMotivoCancelamento().isBlank()) {
                throw new RegraNegocioException("O cancelamento exige um motivo.");
            }
            agendamento.setMotivoCancelamento(request.getMotivoCancelamento());
        }

        agendamento.setStatus(novoStatus);
        Agendamento salvo = agendamentoRepository.save(agendamento);
        return new AgendamentoResponse(salvo);
    }

    @Transactional(readOnly = true)
    public PaginaResponse<AgendamentoResponse> listarAgenda(
            LocalDate data,
            Long salaId,
            StatusAgendamento status,
            Pageable pageable
    ) {
        LocalDateTime inicioDia = data.atStartOfDay();
        LocalDateTime fimDia = data.plusDays(1).atStartOfDay();

        Page<Agendamento> pagina = agendamentoRepository.buscarAgendaDoDia(
                inicioDia, fimDia, salaId, status, pageable
        );

        Page<AgendamentoResponse> paginaResponse = pagina.map(
                agendamento -> new AgendamentoResponse(agendamento)
        );
        return new PaginaResponse<>(paginaResponse);
    }

    private void validarTransicaoStatus(StatusAgendamento atual, StatusAgendamento novo) {
        if (atual == StatusAgendamento.REALIZADO || atual == StatusAgendamento.CANCELADO) {
            throw new RegraNegocioException(atual + " é um status final e não pode ser alterado.");
        }

        if (atual == StatusAgendamento.AGENDADO
                && novo != StatusAgendamento.CONFIRMADO
                && novo != StatusAgendamento.CANCELADO) {
            throw new RegraNegocioException("Transição inválida de AGENDADO para " + novo + ".");
        }

        if (atual == StatusAgendamento.CONFIRMADO
                && novo != StatusAgendamento.REALIZADO
                && novo != StatusAgendamento.CANCELADO) {
            throw new RegraNegocioException("Transição inválida de CONFIRMADO para " + novo + ".");
        }
    }
}