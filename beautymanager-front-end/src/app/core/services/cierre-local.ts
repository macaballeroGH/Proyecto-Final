import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

import { CrearCierreLocal } from '../models/crear-cierre-local';
import { ObtenerCierreLocal } from '../models/obtener-cierre-local';

@Injectable({
  providedIn: 'root',
})
export class CierreLocalService {

  private readonly apiUrl =
    'http://localhost:8080/cierre-local';

  constructor(
    private http: HttpClient
  ) {}

  //========================================
  //Crear cierre del local
  //========================================

  crearCierre(
    datos: CrearCierreLocal
  ): Observable<ObtenerCierreLocal> {

    return this.http.post<ObtenerCierreLocal>(
      `${this.apiUrl}/crear`,
      datos
    );
  }

  //========================================
  //Cancelar cierre programado
  //========================================

  cancelarCierre(
    idCierreLocal: number
  ): Observable<ObtenerCierreLocal> {

    return this.http.put<ObtenerCierreLocal>(
      `${this.apiUrl}/cancelar/${idCierreLocal}`,
      {}
    );
  }

  //========================================
  //Listar todos los cierres
  //========================================

  listarTodos(): Observable<ObtenerCierreLocal[]> {

    return this.http.get<ObtenerCierreLocal[]>(
      `${this.apiUrl}/listar-todos`
    );
  }

  //========================================
  //Listar cierres activos en un período
  //========================================

  listarActivosEnRango(
    inicio: string,
    fin: string
  ): Observable<ObtenerCierreLocal[]> {

    const params = new HttpParams()
      .set('inicio', inicio)
      .set('fin', fin);

    return this.http.get<ObtenerCierreLocal[]>(
      `${this.apiUrl}/listar-activos`,
      { params }
    );
  }
}
