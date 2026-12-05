package com.clinica.agenda_exames.service;

import com.clinica.agenda_exames.dto.PacienteRequest;
import com.clinica.agenda_exames.dto.PacienteResponse;
import com.clinica.agenda_exames.exception.ConflitoException;
import com.clinica.agenda_exames.exception.RecursoNaoEncontradoException;
import com.clinica.agenda_exames.exception.RegraNegocioException;
import com.clinica.agenda_exames.model.Paciente;
import com.clinica.agenda_exames.repository.PacienteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PacienteServiceTest {

    @Mock
    private PacienteRepository pacienteRepository;

    @InjectMocks
    private PacienteService pacienteService;

    @Test
    void deveCadastrarPacienteValidoSalvandoCpfSemMascara() {
        PacienteRequest request = new PacienteRequest(
                "Elisa Martins Costa",
                "905.127.386-02",
                LocalDate.of(1990, 5, 5),
                "(11) 90000-0005",
                null
        );

        Paciente pacienteSalvo = new Paciente(
                1L,
                "Elisa Martins Costa",
                "90512738602",
                LocalDate.of(1990, 5, 5),
                "(11) 90000-0005",
                null
        );

        when(pacienteRepository.existsByCpf("90512738602")).thenReturn(false);
        when(pacienteRepository.save(any(Paciente.class))).thenReturn(pacienteSalvo);

        PacienteResponse response = pacienteService.cadastrar(request);

        assertEquals(1L, response.getId());
        assertEquals("90512738602", response.getCpf());
        verify(pacienteRepository).save(any(Paciente.class));
    }

    @Test
    void deveRecusarCadastroQuandoCpfForInvalido() {
        PacienteRequest request = new PacienteRequest(
                "Elisa Martins Costa",
                "529.982.247-26",
                LocalDate.of(1990, 5, 5),
                null,
                null
        );

        assertThrows(RegraNegocioException.class, () -> pacienteService.cadastrar(request));
        verify(pacienteRepository, never()).save(any());
    }

    @Test
    void deveRecusarCadastroQuandoDataNascimentoEstiverNoFuturo() {
        PacienteRequest request = new PacienteRequest(
                "Elisa Martins Costa",
                "905.127.386-02",
                LocalDate.now().plusDays(1),
                null,
                null
        );

        assertThrows(RegraNegocioException.class, () -> pacienteService.cadastrar(request));
        verify(pacienteRepository, never()).save(any());
    }

    @Test
    void deveRecusarCadastroQuandoCpfJaExistir() {
        PacienteRequest request = new PacienteRequest(
                "Elisa Martins Costa",
                "168.995.350-09",
                LocalDate.of(1990, 5, 5),
                null,
                null
        );

        when(pacienteRepository.existsByCpf("16899535009")).thenReturn(true);

        assertThrows(ConflitoException.class, () -> pacienteService.cadastrar(request));
        verify(pacienteRepository, never()).save(any());
    }

    @Test
    void deveLancarExcecaoQuandoPacienteNaoForEncontrado() {
        when(pacienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> pacienteService.buscarPorId(99L));
    }
}