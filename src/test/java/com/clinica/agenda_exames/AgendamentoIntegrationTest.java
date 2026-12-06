package com.clinica.agenda_exames;

import com.clinica.agenda_exames.dto.AgendamentoRequest;
import com.clinica.agenda_exames.dto.AgendamentoResponse;
import com.clinica.agenda_exames.dto.AtualizarStatusRequest;
import com.clinica.agenda_exames.dto.PacienteRequest;
import com.clinica.agenda_exames.dto.PacienteResponse;
import com.clinica.agenda_exames.dto.PaginaResponse;
import com.clinica.agenda_exames.dto.SalaRequest;
import com.clinica.agenda_exames.dto.SalaResponse;
import com.clinica.agenda_exames.dto.TipoExameRequest;
import com.clinica.agenda_exames.dto.TipoExameResponse;
import com.clinica.agenda_exames.exception.ConflitoException;
import com.clinica.agenda_exames.model.StatusAgendamento;
import com.clinica.agenda_exames.service.AgendamentoService;
import com.clinica.agenda_exames.service.PacienteService;
import com.clinica.agenda_exames.service.SalaService;
import com.clinica.agenda_exames.service.TipoExameService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
class AgendamentoIntegrationTest {

    @Autowired
    private PacienteService pacienteService;

    @Autowired
    private SalaService salaService;

    @Autowired
    private TipoExameService tipoExameService;

    @Autowired
    private AgendamentoService agendamentoService;

    @Test
    void devePermitirHorarioColadoERecusarSobreposicaoNaMesmaSala() {
        PacienteResponse paciente1 = pacienteService.cadastrar(
                new PacienteRequest("Paciente Teste 1", "246.813.579-28", LocalDate.of(1990, 1, 10), null, null)
        );
        PacienteResponse paciente2 = pacienteService.cadastrar(
                new PacienteRequest("Paciente Teste 2", "135.792.468-28", LocalDate.of(1992, 5, 20), null, null)
        );
        SalaResponse sala = salaService.cadastrar(new SalaRequest("Sala Integracao RX 1", true));
        TipoExameResponse exame = tipoExameService.cadastrar(new TipoExameRequest("Raio-X Integracao", 15));

        LocalDate dataFutura = LocalDate.now().plusYears(1);
        LocalDateTime oitoHoras = LocalDateTime.of(dataFutura, LocalTime.of(8, 0));

        AgendamentoResponse primeiro = agendamentoService.criar(
                new AgendamentoRequest(paciente1.getId(), sala.getId(), exame.getId(), oitoHoras)
        );
        assertEquals(oitoHoras.plusMinutes(15), primeiro.getFim());

        AgendamentoResponse segundo = agendamentoService.criar(
                new AgendamentoRequest(paciente2.getId(), sala.getId(), exame.getId(), oitoHoras.plusMinutes(15))
        );
        assertEquals(StatusAgendamento.AGENDADO, segundo.getStatus());

        assertThrows(ConflitoException.class, () ->
                agendamentoService.criar(
                        new AgendamentoRequest(paciente2.getId(), sala.getId(), exame.getId(), oitoHoras.plusMinutes(10))
                )
        );
    }

    @Test
    void devePermitirAgendarNoHorarioDeExameCanceladoEListarAgendaDoDia() {
        PacienteResponse paciente1 = pacienteService.cadastrar(
                new PacienteRequest("Paciente Teste 1", "246.813.579-28", LocalDate.of(1990, 1, 10), null, null)
        );
        PacienteResponse paciente2 = pacienteService.cadastrar(
                new PacienteRequest("Paciente Teste 2", "135.792.468-28", LocalDate.of(1992, 5, 20), null, null)
        );
        SalaResponse sala = salaService.cadastrar(new SalaRequest("Sala Integracao RX 2", true));
        TipoExameResponse exame = tipoExameService.cadastrar(new TipoExameRequest("Raio-X Integracao", 15));

        LocalDate dataFutura = LocalDate.now().plusYears(1);
        LocalDateTime horario = LocalDateTime.of(dataFutura, LocalTime.of(9, 0));

        AgendamentoResponse cancelado = agendamentoService.criar(
                new AgendamentoRequest(paciente1.getId(), sala.getId(), exame.getId(), horario)
        );
        agendamentoService.atualizarStatus(
                cancelado.getId(),
                new AtualizarStatusRequest(StatusAgendamento.CANCELADO, "Paciente pediu para remarcar")
        );

        AgendamentoResponse novo = agendamentoService.criar(
                new AgendamentoRequest(paciente2.getId(), sala.getId(), exame.getId(), horario)
        );
        assertEquals(StatusAgendamento.AGENDADO, novo.getStatus());

        PaginaResponse<AgendamentoResponse> agenda = agendamentoService.listarAgenda(
                dataFutura, sala.getId(), null, PageRequest.of(0, 20)
        );
        assertEquals(2, agenda.getTotalElementos());
    }
}