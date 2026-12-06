import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { TableModule } from 'primeng/table';
import { SelectModule } from 'primeng/select';
import { TagModule } from 'primeng/tag';
import { ButtonModule } from 'primeng/button';
import { AgendaService, Agendamento, Sala } from './agenda.service';

@Component({
  selector: 'app-root',
  imports: [DatePipe, FormsModule, TableModule, SelectModule, TagModule, ButtonModule],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App implements OnInit {
  private readonly agendaService = inject(AgendaService);

  salas = signal<Sala[]>([]);
  agendamentos = signal<Agendamento[]>([]);
  carregando = signal(false);
  erro = signal<string | null>(null);

  dataSelecionada = new Date().toISOString().slice(0, 10);
  salaSelecionada: number | null = null;

  ngOnInit(): void {
    this.carregarSalas();
    this.buscarAgenda();
  }

  carregarSalas(): void {
    this.agendaService.listarSalas().subscribe({
      next: (dados) => this.salas.set(dados),
      error: () => this.erro.set('Não foi possível carregar as salas. Verifique se a API está rodando em localhost:8080.')
    });
  }

  buscarAgenda(): void {
    if (!this.dataSelecionada) {
      return;
    }

    this.carregando.set(true);
    this.erro.set(null);

    this.agendaService.listarAgenda(this.dataSelecionada, this.salaSelecionada).subscribe({
      next: (pagina) => {
        this.agendamentos.set(pagina.conteudo);
        this.carregando.set(false);
      },
      error: () => {
        this.erro.set('Erro ao carregar a agenda. Verifique se o backend está rodando em localhost:8080.');
        this.carregando.set(false);
      }
    });
  }

  corDoStatus(status: Agendamento['status']): 'info' | 'success' | 'secondary' | 'danger' {
    switch (status) {
      case 'AGENDADO':
        return 'info';
      case 'CONFIRMADO':
        return 'success';
      case 'REALIZADO':
        return 'secondary';
      case 'CANCELADO':
        return 'danger';
    }
  }
}
