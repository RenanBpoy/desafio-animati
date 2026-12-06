import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Sala {
  id: number;
  nome: string;
  ativa: boolean;
}

export interface Agendamento {
  id: number;
  paciente: { id: number; nome: string };
  sala: { id: number; nome: string };
  tipoExame: { id: number; nome: string; duracaoMinutos: number };
  inicio: string;
  fim: string;
  status: 'AGENDADO' | 'CONFIRMADO' | 'REALIZADO' | 'CANCELADO';
  motivoCancelamento: string | null;
}

export interface PaginaResponse<T> {
  conteudo: T[];
  pagina: number;
  tamanho: number;
  totalElementos: number;
  totalPaginas: number;
}

@Injectable({
  providedIn: 'root'
})
export class AgendaService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8080';

  listarSalas(): Observable<Sala[]> {
    return this.http.get<Sala[]>(`${this.apiUrl}/salas`);
  }

  listarAgenda(data: string, salaId: number | null): Observable<PaginaResponse<Agendamento>> {
    let params = new HttpParams()
      .set('data', data)
      .set('page', '0')
      .set('size', '50');

    if (salaId !== null) {
      params = params.set('salaId', salaId.toString());
    }

    return this.http.get<PaginaResponse<Agendamento>>(`${this.apiUrl}/agendamentos`, { params });
  }
}