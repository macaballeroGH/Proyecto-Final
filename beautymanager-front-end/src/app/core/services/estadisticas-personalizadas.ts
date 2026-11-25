import { Injectable } from '@angular/core';
import { ResultadoEstadisticaPersonalizada } from '../models/resultado-estadistica-personalizada';
import { Observable } from 'rxjs';
import { HttpClient, HttpParams } from '@angular/common/http';
import { ObtenerEstadisticaPersonalizada } from '../models/obtener-estadistica-personalizada';
import { GuardarEstadisticaPersonalizada } from '../models/guardar-estadistica-personalizada';
import { CatalogoEstadisticasPersonalizadas } from '../models/catalogo-estadisticas-personalizadas';

@Injectable({
  providedIn: 'root',
})
export class EstadisticasPersonalizadasService {

  private readonly apiUrl =
    'http://localhost:8080/estadisticas/personalizadas';

  constructor(private http: HttpClient) {}

  //========================================
  //Obtener catálogo
  //========================================

  obtenerCatalogo(): Observable<CatalogoEstadisticasPersonalizadas> {

    return this.http.get<CatalogoEstadisticasPersonalizadas>(
      `${this.apiUrl}/catalogo`
    );
  }

  //========================================
  //Listar estadísticas
  //========================================

  listar(): Observable<ObtenerEstadisticaPersonalizada[]> {

    return this.http.get<ObtenerEstadisticaPersonalizada[]>(
      this.apiUrl
    );
  }

  //========================================
  //Crear
  //========================================

  crear(
    datos: GuardarEstadisticaPersonalizada
  ): Observable<ObtenerEstadisticaPersonalizada> {

    return this.http.post<ObtenerEstadisticaPersonalizada>(
      this.apiUrl,
      datos
    );
  }

  //========================================
  //Actualizar
  //========================================

  actualizar(
    id: number,
    datos: GuardarEstadisticaPersonalizada
  ): Observable<ObtenerEstadisticaPersonalizada> {

    return this.http.put<ObtenerEstadisticaPersonalizada>(
      `${this.apiUrl}/${id}`,
      datos
    );
  }

  //========================================
  //Cambiar estado
  //========================================

  cambiarEstado(
    id: number,
    activo: boolean
  ): Observable<ObtenerEstadisticaPersonalizada> {

    const accion = activo ? 'activar' : 'desactivar';

    return this.http.patch<ObtenerEstadisticaPersonalizada>(
      `${this.apiUrl}/${id}/${accion}`,
      {}
    );
  }

  //========================================
  //Ejecutar
  //========================================

  ejecutar(
    id: number,
    fechaInicio: string,
    fechaFin: string
  ): Observable<ResultadoEstadisticaPersonalizada> {

    const params = new HttpParams()
      .set('fechaInicio', fechaInicio)
      .set('fechaFin', fechaFin);

    return this.http.get<ResultadoEstadisticaPersonalizada>(
      `${this.apiUrl}/${id}/ejecutar`,
      { params }
    );
  }
}
