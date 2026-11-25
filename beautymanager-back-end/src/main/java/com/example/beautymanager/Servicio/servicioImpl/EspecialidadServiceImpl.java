package com.example.beautymanager.Servicio.servicioImpl;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.beautymanager.Modelo.DTO.ActualizarEspecialidadDTO;
import com.example.beautymanager.Modelo.DTO.CrearEspecialidadDTO;
import com.example.beautymanager.Modelo.DTO.ObtenerEspecialidadDTO;
import com.example.beautymanager.Modelo.Entidad.EspecialidadEntity;
import com.example.beautymanager.Modelo.Enums.EstadoEspecialidadEnums;
import com.example.beautymanager.Repositorio.EspecialidadRepository;
import com.example.beautymanager.Servicio.AuditoriaService;
import com.example.beautymanager.Servicio.EspecialidadService;
import com.example.beautymanager.exception.BusinessException;

@Service 
public class EspecialidadServiceImpl implements EspecialidadService {

    private final EspecialidadRepository especialidadRepository;
    private final AuditoriaService auditoriaService;

    public EspecialidadServiceImpl(
        EspecialidadRepository especialidadRepository,
        AuditoriaService auditoriaService
    ) {

        this.especialidadRepository = especialidadRepository;
        this.auditoriaService = auditoriaService;
    }

    //========================================
    //Crear especialidad
    //========================================

    @Override
    @Transactional
    public ObtenerEspecialidadDTO crearEspecialidad(
        CrearEspecialidadDTO datos
    ) {

        if (datos == null) {
            throw new BusinessException(
                "Los datos son obligatorios"
            );
        }

        String nombre = validarNombre(
            datos.getNombre()
        );

        if (
            especialidadRepository
                .existsByNombreIgnoreCase(nombre)
        ) {

            throw new BusinessException(
                "Ya existe una especialidad con ese nombre"
            );
        }

        EspecialidadEntity especialidad =
            new EspecialidadEntity();

        especialidad.setNombre(nombre);

        especialidad.setDescripcion(
            normalizarDescripcion(datos.getDescripcion())
        );

        especialidad.setEstado(
            EstadoEspecialidadEnums.ACTIVO
        );

        //====================================
        //Guardar especialidad
        //====================================

        especialidad =
            especialidadRepository.save(especialidad);

        //====================================
        //Registrar auditoría de creación
        //====================================

        auditoriaService.registrarCambioSesion(
            "CREAR_ESPECIALIDAD",
            "especialidad",
            especialidad.getId(),
            "Se creó la especialidad: "
                + especialidad.getNombre(),
            Map.of(),
            datosAuditoriaEspecialidad(especialidad)
        );

        return toMap(especialidad);
    }

    //========================================
    //Actualizar especialidad
    //========================================

    @Override
    @Transactional
    public ObtenerEspecialidadDTO actualizarEspecialidad(
        Long id,
        ActualizarEspecialidadDTO datos
    ) {

        EspecialidadEntity especialidad =
            obtenerEntidad(id);

        if (datos == null) {
            throw new BusinessException(
                "Los datos son obligatorios"
            );
        }

        //====================================
        //Guardar valores anteriores
        //====================================

        Map<String, Object> valoresAnteriores =
            datosAuditoriaEspecialidad(especialidad);

        //====================================
        //Actualizar nombre
        //====================================

        if (datos.getNombre() != null) {

            String nombre = validarNombre(
                datos.getNombre()
            );

            if (
                especialidadRepository
                    .existsByNombreIgnoreCaseAndIdNot(
                        nombre,
                        id
                    )
            ) {

                throw new BusinessException(
                    "Ya existe otra especialidad con ese nombre"
                );
            }

            especialidad.setNombre(nombre);
        }

        //====================================
        //Actualizar descripción
        //====================================

        if (datos.getDescripcion() != null) {

            especialidad.setDescripcion(
                normalizarDescripcion(
                    datos.getDescripcion()
                )
            );
        }

        //====================================
        //Actualizar estado
        //====================================

        if (datos.getEstado() != null) {

            especialidad.setEstado(
                datos.getEstado()
            );
        }

        //====================================
        //Guardar especialidad actualizada
        //====================================

        especialidad =
            especialidadRepository.save(especialidad);

        //====================================
        //Registrar auditoría de actualización
        //====================================

        auditoriaService.registrarCambioSesion(
            "ACTUALIZAR_ESPECIALIDAD",
            "especialidad",
            especialidad.getId(),
            "Se actualizó la especialidad: "
                + especialidad.getNombre(),
            valoresAnteriores,
            datosAuditoriaEspecialidad(especialidad)
        );

        return toMap(especialidad);
    }

    //========================================
    //Buscar por ID
    //========================================

    @Override
    @Transactional(readOnly = true)
    public ObtenerEspecialidadDTO buscarPorId(
        Long id
    ) {

        return toMap(
            obtenerEntidad(id)
        );
    }

    //========================================
    //Listar todas
    //========================================

    @Override
    @Transactional(readOnly = true)
    public List<ObtenerEspecialidadDTO> listarTodas() {

        return especialidadRepository
            .findAllByOrderByNombreAsc()
            .stream()
            .map(this::toMap)
            .toList();
    }

    //========================================
    //Listar activas
    //========================================

    @Override
    @Transactional(readOnly = true)
    public List<ObtenerEspecialidadDTO> listarActivas() {

        return especialidadRepository
            .findByEstadoOrderByNombreAsc(
                EstadoEspecialidadEnums.ACTIVO
            )
            .stream()
            .map(this::toMap)
            .toList();
    }

    //========================================
    //Activar especialidad
    //========================================

    @Override
    @Transactional
    public ObtenerEspecialidadDTO activarEspecialidad(
        Long id
    ) {

        EspecialidadEntity especialidad =
            obtenerEntidad(id);

        //====================================
        //Guardar estado anterior
        //====================================

        Map<String, Object> valoresAnteriores =
            datosAuditoriaEspecialidad(especialidad);

        //====================================
        //Activar especialidad
        //====================================

        especialidad.setEstado(
            EstadoEspecialidadEnums.ACTIVO
        );

        //====================================
        //Guardar cambio
        //====================================

        especialidad =
            especialidadRepository.save(especialidad);

        //====================================
        //Registrar auditoría de activación
        //====================================

        auditoriaService.registrarCambioSesion(
            "ACTIVAR_ESPECIALIDAD",
            "especialidad",
            especialidad.getId(),
            "Se activó la especialidad: "
                + especialidad.getNombre(),
            valoresAnteriores,
            datosAuditoriaEspecialidad(especialidad)
        );

        return toMap(especialidad);
    }

    //========================================
    //Desactivar especialidad
    //========================================

    @Override
    @Transactional
    public ObtenerEspecialidadDTO desactivarEspecialidad(
        Long id
    ) {

        EspecialidadEntity especialidad =
            obtenerEntidad(id);

        //====================================
        //Guardar estado anterior
        //====================================

        Map<String, Object> valoresAnteriores =
            datosAuditoriaEspecialidad(especialidad);

        //====================================
        //Desactivar especialidad
        //====================================

        especialidad.setEstado(
            EstadoEspecialidadEnums.INACTIVO
        );

        //====================================
        //Guardar cambio
        //====================================

        especialidad =
            especialidadRepository.save(especialidad);

        //====================================
        //Registrar auditoría de desactivación
        //====================================

        auditoriaService.registrarCambioSesion(
            "DESACTIVAR_ESPECIALIDAD",
            "especialidad",
            especialidad.getId(),
            "Se desactivó la especialidad: "
                + especialidad.getNombre(),
            valoresAnteriores,
            datosAuditoriaEspecialidad(especialidad)
        );

        return toMap(especialidad);
    }

    //========================================
    //Validaciones
    //========================================

    private EspecialidadEntity obtenerEntidad(
        Long id
    ) {

        if (id == null) {

            throw new BusinessException(
                "El ID de la especialidad es obligatorio"
            );
        }

        return especialidadRepository.findById(id)
            .orElseThrow(() ->
                new BusinessException(
                    "Especialidad no encontrada"
                )
            );
    }

    private String validarNombre(
        String nombre
    ) {

        if (
            nombre == null ||
            nombre.isBlank()
        ) {

            throw new BusinessException(
                "El nombre de la especialidad es obligatorio"
            );
        }

        String normalizado = nombre.trim();

        if (normalizado.length() > 150) {

            throw new BusinessException(
                "El nombre no puede superar los 150 caracteres"
            );
        }

        return normalizado;
    }

    private String normalizarDescripcion(
        String descripcion
    ) {

        if (
            descripcion == null ||
            descripcion.isBlank()
        ) {
            return null;
        }

        String normalizada = descripcion.trim();

        if (normalizada.length() > 1000) {

            throw new BusinessException(
                "La descripción no puede superar los 1000 caracteres"
            );
        }

        return normalizada;
    }

    //========================================
    //Datos para auditoría
    //========================================

    private Map<String, Object> datosAuditoriaEspecialidad(
        EspecialidadEntity especialidad
    ) {

        Map<String, Object> datos =
            new LinkedHashMap<>();

        datos.put(
            "nombre",
            especialidad.getNombre()
        );

        datos.put(
            "descripcion",
            especialidad.getDescripcion()
        );

        datos.put(
            "estado",
            especialidad.getEstado()
        );

        return datos;
    }

    //========================================
    //Mapeo a DTO
    //========================================

    private ObtenerEspecialidadDTO toMap(
        EspecialidadEntity especialidad
    ) {

        ObtenerEspecialidadDTO dto =
            new ObtenerEspecialidadDTO();

        dto.setId(especialidad.getId());

        dto.setNombre(
            especialidad.getNombre()
        );

        dto.setDescripcion(
            especialidad.getDescripcion()
        );

        dto.setEstado(
            especialidad.getEstado()
        );

        return dto;
    }
}
