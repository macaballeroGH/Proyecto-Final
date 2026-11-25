import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { ObtenerCuentaBancariaSimulada }
  from '../models/obtener-cuenta-bancaria-simulada';

import { RecargarDesdeBanco }
  from '../models/recargar-desde-banco';

import { ObtenerBilletera }
  from '../models/obtener-billetera';

@Injectable({
  providedIn: 'root',
})
export class BancoSimuladoService {

  private apiUrl = 'http://localhost:8080/banco-simulado';

  constructor(
    private http: HttpClient
  ) {}


  //========================================
  //Consultar cuenta bancaria simulada
  //========================================

  obtenerMiCuenta():
    Observable<ObtenerCuentaBancariaSimulada> {

    return this.http.get<ObtenerCuentaBancariaSimulada>(
      `${this.apiUrl}/mi-cuenta`
    );
  }


  //========================================
  //Recargar billetera desde banco simulado
  //========================================

  recargar(
    datos: RecargarDesdeBanco
  ): Observable<ObtenerBilletera> {

    return this.http.post<ObtenerBilletera>(
      `${this.apiUrl}/recargar`,
      datos
    );
  }
}
