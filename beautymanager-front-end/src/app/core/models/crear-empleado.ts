import { EspecialidadEmpleado } from "../enums/especialidadEmpleado";
import { CrearHorarioEmpleado } from "./crear-horario-empleado";

export interface CrearEmpleado {
    nombre: string;
    apellido: string;
    email: string;
    password: string;
    telefono: string;

    // Compatibilidad temporal con el backend anterior
    especialidad?: EspecialidadEmpleado;

    // Nuevas especialidades múltiples
    especialidadesIds?: number[];

    horarios: CrearHorarioEmpleado[];
}