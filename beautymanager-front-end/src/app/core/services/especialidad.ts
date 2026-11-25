import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

import { Especialidad } from '../models/obtener-especialidad';
import { CrearEspecialidad } from '../models/crear-especialidad';
import { ActualizarEspecialidad } from '../models/actualizar-especialidad';

@Injectable({
  providedIn: 'root',
})
export class EspecialidadService {

    private apiUrl = 'http://localhost:8080/especialidades';

    constructor(private http: HttpClient) {}

    crearEspecialidad(
        datos: CrearEspecialidad
    ): Observable<Especialidad> {

        return this.http.post<Especialidad>(
            `${this.apiUrl}/crear`,
            datos
        );
    }

    actualizarEspecialidad(
        id: number,
        datos: ActualizarEspecialidad
    ): Observable<Especialidad> {

        return this.http.put<Especialidad>(
            `${this.apiUrl}/actualizar/${id}`,
            datos
        );
    }

    buscarPorId(id: number): Observable<Especialidad> {

        return this.http.get<Especialidad>(
            `${this.apiUrl}/id/${id}`
        );
    }

    listarTodas(): Observable<Especialidad[]> {

        return this.http.get<Especialidad[]>(
            `${this.apiUrl}/listar`
        );
    }

    listarActivas(): Observable<Especialidad[]> {

        return this.http.get<Especialidad[]>(
            `${this.apiUrl}/activas`
        );
    }

    activarEspecialidad(id: number): Observable<Especialidad> {

        return this.http.put<Especialidad>(
            `${this.apiUrl}/activar/${id}`,
            {}
        );
    }

    desactivarEspecialidad(id: number): Observable<Especialidad> {

        return this.http.put<Especialidad>(
            `${this.apiUrl}/desactivar/${id}`,
            {}
        );
    }
}
