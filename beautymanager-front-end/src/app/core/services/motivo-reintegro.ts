import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CrearMotivoReintegro } from '../models/crear-motivo-reintegro';
import { ObtenerMotivoReintegro } from '../models/obtener-motivo-reintegro';
import { ActualizarMotivoReintegro } from '../models/actualizar-motivo-reintegro';

@Injectable({
  providedIn: 'root',
})
export class MotivoReintegroService {

   private readonly apiUrl =
    'http://localhost:8080/motivo-reintegro';

  constructor(private http: HttpClient) {}

  //========================================
  //Crear motivo de reintegro
  //========================================
  crearMotivo(
    datos: CrearMotivoReintegro
  ): Observable<ObtenerMotivoReintegro> {

    return this.http.post<ObtenerMotivoReintegro>(
      `${this.apiUrl}/crear`,
      datos
    );
  }

  //========================================
  //Actualizar motivo de reintegro
  //========================================
  actualizarMotivo(
    id: number,
    datos: ActualizarMotivoReintegro
  ): Observable<ObtenerMotivoReintegro> {

    return this.http.put<ObtenerMotivoReintegro>(
      `${this.apiUrl}/actualizar/${id}`,
      datos
    );
  }

  //========================================
  //Obtener motivo por ID
  //========================================
  obtenerPorId(
    id: number
  ): Observable<ObtenerMotivoReintegro> {

    return this.http.get<ObtenerMotivoReintegro>(
      `${this.apiUrl}/id/${id}`
    );
  }

  //========================================
  //Listar todos los motivos
  //========================================
  listarTodos(): Observable<ObtenerMotivoReintegro[]> {

    return this.http.get<ObtenerMotivoReintegro[]>(
      `${this.apiUrl}/listar-todos`
    );
  }

  //========================================
  //Listar motivos activos
  //========================================
  listarActivos(): Observable<ObtenerMotivoReintegro[]> {

    return this.http.get<ObtenerMotivoReintegro[]>(
      `${this.apiUrl}/listar-activos`
    );
  }
}
