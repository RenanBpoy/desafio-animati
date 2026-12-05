package com.clinica.agenda_exames.service;

import com.clinica.agenda_exames.dto.AgendamentoRequest;
import com.clinica.agenda_exames.dto.AgendamentoResponse;
import com.clinica.agenda_exames.dto.AtualizarStatusRequest;
import com.clinica.agenda_exames.exception.ConflitoException;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AgendamentoServiceTest {

    @Mock
    private AgendamentoRepository agendamentoRepository;

    @Mock
    private PacienteRepository pacienteRepository;

    @Mock
    private SalaRepository salaRepository;

    @Mock
    private TipoExameRepository tipoExameRepository;

    @InjectMocks
    private AgendamentoService agendamentoService;

    private Paciente paciente;
    private Sala salaAtiva;
    private Sala salaInativa;
    private TipoExame tipoExame;

    @BeforeEach
    void setUp() {
        paciente = new Paciente(1L, "Ana Paula Rocha", "52998224725", LocalDate.of(1988, 3, 14), null, null);
        salaAtiva = new Sala(1L, "Sala RX 1", true);
        salaInativa = new Sala(4L, "Sala RX 2", false);
        tipoExame = new TipoExame(1L, "Raio-X de tórax", 15);
    }

    @Test
    void deveCriarAgendamentoCalculandoHorarioDeFim() {
        LocalDateTime inicio = LocalDateTime.now().plusDays(1);
        AgendamentoRequest request = new AgendamentoRequest(1L, 1L, 1L, inicio);

        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(paciente));
        when(salaRepository.findById(1L)).thenReturn(Optional.of(salaAtiva));
        when(tipoExameRepository.findById(1L)).thenReturn(Optional.of(tipoExame));
        when(agendamentoRepository.existeConflitoSala(1L, inicio, inicio.plusMinutes(15), StatusAgendamento.CANCELADO))
                .thenReturn(false);
        when(agendamentoRepository.existeConflitoPaciente(1L, inicio, inicio.plusMinutes(15), StatusAgendamento.CANCELADO))
                .thenReturn(false);
        when(agendamentoRepository.save(any(Agendamento.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AgendamentoResponse response = agendamentoService.criar(request);

        assertEquals(inicio.plusMinutes(15), response.getFim());
        assertEquals(StatusAgendamento.AGENDADO, response.getStatus());
        verify(agendamentoRepository).save(any(Agendamento.class));
    }

    @Test
    void deveRecusarAgendamentoNoPassado() {
        AgendamentoRequest request = new AgendamentoRequest(1L, 1L, 1L, LocalDateTime.now().minusDays(1));

        assertThrows(RegraNegocioException.class, () -> agendamentoService.criar(request));
        verify(agendamentoRepository, never()).save(any());
    }

    @Test
    void deveRecusarAgendamentoEmSalaInativa() {
        LocalDateTime inicio = LocalDateTime.now().plusDays(1);
        AgendamentoRequest request = new AgendamentoRequest(1L, 4L, 1L, inicio);

        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(paciente));
        when(salaRepository.findById(4L)).thenReturn(Optional.of(salaInativa));
        when(tipoExameRepository.findById(1L)).thenReturn(Optional.of(tipoExame));

        assertThrows(RegraNegocioException.class, () -> agendamentoService.criar(request));
        verify(agendamentoRepository, never()).save(any());
    }

    @Test
    void deveRecusarAgendamentoQuandoHouverConflitoNaMesmaSala() {
        LocalDateTime inicio = LocalDateTime.now().plusDays(1);
        AgendamentoRequest request = new AgendamentoRequest(1L, 1L, 1L, inicio);

        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(paciente));
        when(salaRepository.findById(1L)).thenReturn(Optional.of(salaAtiva));
        when(tipoExameRepository.findById(1L)).thenReturn(Optional.of(tipoExame));
        when(agendamentoRepository.existeConflitoSala(1L, inicio, inicio.plusMinutes(15), StatusAgendamento.CANCELADO))
                .thenReturn(true);

        assertThrows(ConflitoException.class, () -> agendamentoService.criar(request));
        verify(agendamentoRepository, never()).save(any());
    }

    @Test
    void deveRecusarAgendamentoQuandoPacienteJaTiverExameNoMesmoHorario() {
        LocalDateTime inicio = LocalDateTime.now().plusDays(1);
        AgendamentoRequest request = new AgendamentoRequest(1L, 1L, 1L, inicio);

        when(pacienteRepository.findById(1L)).thenReturn(Optional.of(paciente));
        when(salaRepository.findById(1L)).thenReturn(Optional.of(salaAtiva));
        when(tipoExameRepository.findById(1L)).thenReturn(Optional.of(tipoExame));
        when(agendamentoRepository.existeConflitoSala(1L, inicio, inicio.plusMinutes(15), StatusAgendamento.CANCELADO))
                .thenReturn(false);
        when(agendamentoRepository.existeConflitoPaciente(1L, inicio, inicio.plusMinutes(15), StatusAgendamento.CANCELADO))
                .thenReturn(true);

        assertThrows(ConflitoException.class, () -> agendamentoService.criar(request));
        verify(agendamentoRepository, never()).save(any());
    }

    @Test
    void deveConfirmarAgendamentoQuandoStatusForAgendado() {
        Agendamento agendamento = new Agendamento(
                1L, paciente, salaAtiva, tipoExame,
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusMinutes(15),
                StatusAgendamento.AGENDADO, null
        );
        AtualizarStatusRequest request = new AtualizarStatusRequest(StatusAgendamento.CONFIRMADO, null);

        when(agendamentoRepository.findById(1L)).thenReturn(Optional.of(agendamento));
        when(agendamentoRepository.save(any(Agendamento.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AgendamentoResponse response = agendamentoService.atualizarStatus(1L, request);

        assertEquals(StatusAgendamento.CONFIRMADO, response.getStatus());
    }

    @Test
    void deveRecusarAlteracaoDeStatusFinal() {
        Agendamento agendamento = new Agendamento(
                4L, paciente, salaAtiva, tipoExame,
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusMinutes(15),
                StatusAgendamento.CANCELADO, "Paciente pediu para remarcar"
        );
        AtualizarStatusRequest request = new AtualizarStatusRequest(StatusAgendamento.CONFIRMADO, null);

        when(agendamentoRepository.findById(4L)).thenReturn(Optional.of(agendamento));

        assertThrows(RegraNegocioException.class, () -> agendamentoService.atualizarStatus(4L, request));
        verify(agendamentoRepository, never()).save(any());
    }

    @Test
    void deveRecusarPularDeAgendadoDiretoParaRealizado() {
        Agendamento agendamento = new Agendamento(
                1L, paciente, salaAtiva, tipoExame,
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusMinutes(15),
                StatusAgendamento.AGENDADO, null
        );
        AtualizarStatusRequest request = new AtualizarStatusRequest(StatusAgendamento.REALIZADO, null);

        when(agendamentoRepository.findById(1L)).thenReturn(Optional.of(agendamento));

        assertThrows(RegraNegocioException.class, () -> agendamentoService.atualizarStatus(1L, request));
        verify(agendamentoRepository, never()).save(any());
    }

    @Test
    void deveRecusarCancelamentoSemMotivo() {
        Agendamento agendamento = new Agendamento(
                3L, paciente, salaAtiva, tipoExame,
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusMinutes(15),
                StatusAgendamento.AGENDADO, null
        );
        AtualizarStatusRequest request = new AtualizarStatusRequest(StatusAgendamento.CANCELADO, null);

        when(agendamentoRepository.findById(3L)).thenReturn(Optional.of(agendamento));

        assertThrows(RegraNegocioException.class, () -> agendamentoService.atualizarStatus(3L, request));
        verify(agendamentoRepository, never()).save(any());
    }

    @Test
    void deveCancelarAgendamentoComMotivo() {
        Agendamento agendamento = new Agendamento(
                3L, paciente, salaAtiva, tipoExame,
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(1).plusMinutes(15),
                StatusAgendamento.AGENDADO, null
        );
        AtualizarStatusRequest request = new AtualizarStatusRequest(
                StatusAgendamento.CANCELADO, "Paciente pediu para remarcar"
        );

        when(agendamentoRepository.findById(3L)).thenReturn(Optional.of(agendamento));
        when(agendamentoRepository.save(any(Agendamento.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AgendamentoResponse response = agendamentoService.atualizarStatus(3L, request);

        assertEquals(StatusAgendamento.CANCELADO, response.getStatus());
        assertEquals("Paciente pediu para remarcar", response.getMotivoCancelamento());
    }
}