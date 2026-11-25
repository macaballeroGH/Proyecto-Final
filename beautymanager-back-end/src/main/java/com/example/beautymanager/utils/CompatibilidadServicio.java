package com.example.beautymanager.utils;

import java.util.HashSet;
import java.util.Set;

import com.example.beautymanager.Modelo.Entidad.CategoriaServicioEntity;
import com.example.beautymanager.Modelo.Entidad.EmpleadoEntity;
import com.example.beautymanager.Modelo.Entidad.EspecialidadEntity;
import com.example.beautymanager.Modelo.Entidad.ServicioEntity;
import com.example.beautymanager.Modelo.Enums.EstadoEspecialidadEnums;

public final class CompatibilidadServicio {

    private CompatibilidadServicio() {
    }

    //========================================
    //Verificar compatibilidad entre
    //empleada y servicio
    //========================================
    public static boolean puedeRealizar(
            EmpleadoEntity empleado,
            ServicioEntity servicio) {

        if (empleado == null ||
                servicio == null ||
                servicio.getCategoria() == null) {

            return false;
        }

        CategoriaServicioEntity categoria = servicio.getCategoria();

        //========================================
        //Especialidades habilitadas
        //para esta categoría
        //========================================
        Set<EspecialidadEntity> especialidadesCategoria =
                categoria.getEspecialidades();

        if (especialidadesCategoria == null ||
                especialidadesCategoria.isEmpty()) {

            return false;
        }

        //========================================
        //Especialidades de la empleada
        //========================================
        Set<EspecialidadEntity> especialidadesEmpleado =
                empleado.getEspecialidades();

        if (especialidadesEmpleado == null ||
                especialidadesEmpleado.isEmpty()) {

            return false;
        }

        //========================================
        //Obtener IDs de especialidades
        //habilitadas y activas
        //========================================
        Set<Long> idsHabilitados = new HashSet<>();

        for (EspecialidadEntity especialidad : especialidadesCategoria) {

            if (especialidad == null ||
                    especialidad.getId() == null ||
                    especialidad.getEstado() != EstadoEspecialidadEnums.ACTIVO) {

                continue;
            }

            idsHabilitados.add(especialidad.getId());
        }

        if (idsHabilitados.isEmpty()) {
            return false;
        }

        //========================================
        //Comprobar las especialidades
        //de la empleada
        //========================================
        for (EspecialidadEntity especialidad : especialidadesEmpleado) {

            if (especialidad == null ||
                    especialidad.getId() == null ||
                    especialidad.getEstado() != EstadoEspecialidadEnums.ACTIVO) {

                continue;
            }

            String codigoLegado = especialidad.getCodigoLegado();

            //Recepción no habilita a realizar tratamientos
            if ("RECEPCION".equals(codigoLegado)) {
                continue;
            }

            //Conservar la regla especial de Multifuncional
            if ("MULTIFUNCIONAL".equals(codigoLegado)) {
                return true;
            }

            //Comparar por ID, no por nombre
            if (idsHabilitados.contains(especialidad.getId())) {
                return true;
            }
        }

        return false;
    }
}