import { EspecialidadEmpleado } from "../enums/especialidadEmpleado";
import { EstadoEmpleado } from "../enums/estadoEmpleado";
import { EstadoUsuario } from "../enums/estadoUsuario";
import { Especialidad } from "./obtener-especialidad";

export interface Empleado {
    idEmpleado: number;
    idUsuario: number;

    nombre: string;
    apellido: string;
    email: string;
    telefono: string;
    fotoPerfil: string | null;
    estadoUsuario: EstadoUsuario;

    especialidad:EspecialidadEmpleado;
    especialidades?: Especialidad[];
    fechaAlta: string;
    fechaBaja: string | null;
    estadoEmpleado: EstadoEmpleado;
}