package com.example.beautymanager.Servicio.servicioImpl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.beautymanager.Modelo.DTO.ActualizarMotivoReintegroDTO;
import com.example.beautymanager.Modelo.DTO.CrearMotivoReintegroDTO;
import com.example.beautymanager.Modelo.DTO.ObtenerMotivoReintegroDTO;
import com.example.beautymanager.Modelo.Entidad.MotivoReintegroEntity;
import com.example.beautymanager.Modelo.Enums.EstadoMotivoReintegroEnums;
import com.example.beautymanager.Repositorio.MotivoReintegroRepository;
import com.example.beautymanager.Servicio.MotivoReintegroService;
import com.example.beautymanager.exception.BusinessException;

@Service 
public class MotivoReintegroServiceImpl implements MotivoReintegroService {

    private final MotivoReintegroRepository motivoReintegroRepository;

    public MotivoReintegroServiceImpl(
            MotivoReintegroRepository motivoReintegroRepository) {

        this.motivoReintegroRepository = motivoReintegroRepository;
    }

    //====================================
    //Crear motivo de reintegro
    //====================================
    @Override
    @Transactional
    public ObtenerMotivoReintegroDTO crearMotivo(
            CrearMotivoReintegroDTO datos) {

        if (datos == null) {
            throw new BusinessException(
                "Los datos del motivo son obligatorios"
            );
        }

        String nombre = validarNombre(datos.getNombre());

        if (datos.getCausaBase() == null) {
            throw new BusinessException(
                "Debés seleccionar una política de reintegro"
            );
        }

        if (motivoReintegroRepository.existsByNombreIgnoreCase(nombre)) {
            throw new BusinessException(
                "Ya existe un motivo de reintegro con ese nombre"
            );
        }

        MotivoReintegroEntity motivo = new MotivoReintegroEntity();

        motivo.setNombre(nombre);
        motivo.setDescripcion(
            normalizarDescripcion(datos.getDescripcion())
        );
        motivo.setCausaBase(datos.getCausaBase());
        motivo.setEstado(EstadoMotivoReintegroEnums.ACTIVO);

        return toMap(motivoReintegroRepository.save(motivo));
    }

    //====================================
    //Actualizar motivo de reintegro
    //====================================
    @Override
    @Transactional
    public ObtenerMotivoReintegroDTO actualizarMotivo(
            Long id,
            ActualizarMotivoReintegroDTO datos) {

        if (datos == null) {
            throw new BusinessException(
                "Los datos para actualizar son obligatorios"
            );
        }

        MotivoReintegroEntity motivo = obtenerEntidadPorId(id);

        //====================================
        //Actualizar nombre
        //====================================
        if (datos.getNombre() != null) {

            String nuevoNombre = validarNombre(datos.getNombre());

            if (!motivo.getNombre().equalsIgnoreCase(nuevoNombre) &&
                    motivoReintegroRepository.existsByNombreIgnoreCase(nuevoNombre)) {

                throw new BusinessException(
                    "Ya existe un motivo de reintegro con ese nombre"
                );
            }

            motivo.setNombre(nuevoNombre);
        }

        //====================================
        //Actualizar descripción
        //====================================
        if (datos.getDescripcion() != null) {

            motivo.setDescripcion(
                normalizarDescripcion(datos.getDescripcion())
            );
        }

        //====================================
        //Actualizar política asociada
        //====================================
        if (datos.getCausaBase() != null) {

            motivo.setCausaBase(datos.getCausaBase());
        }

        //====================================
        //Activar o desactivar
        //====================================
        if (datos.getEstado() != null) {

            motivo.setEstado(datos.getEstado());
        }

        return toMap(motivoReintegroRepository.save(motivo));
    }

    //====================================
    //Obtener por ID
    //====================================
    @Override
    @Transactional(readOnly = true)
    public ObtenerMotivoReintegroDTO obtenerPorId(Long id) {

        return toMap(obtenerEntidadPorId(id));
    }

    //====================================
    //Listar todos
    //====================================
    @Override
    @Transactional(readOnly = true)
    public List<ObtenerMotivoReintegroDTO> listarTodos() {

        return motivoReintegroRepository
            .findAllByOrderByNombreAsc()
            .stream()
            .map(this::toMap)
            .toList();
    }

    //====================================
    //Listar activos
    //====================================
    @Override
    @Transactional(readOnly = true)
    public List<ObtenerMotivoReintegroDTO> listarActivos() {

        return motivoReintegroRepository
            .findByEstadoOrderByNombreAsc(
                EstadoMotivoReintegroEnums.ACTIVO
            )
            .stream()
            .map(this::toMap)
            .toList();
    }

    //====================================
    //Validar nombre
    //====================================
    private String validarNombre(String nombre) {

        if (nombre == null || nombre.isBlank()) {
            throw new BusinessException(
                "El nombre del motivo es obligatorio"
            );
        }

        String nombreNormalizado = nombre.trim();

        if (nombreNormalizado.length() > 150) {
            throw new BusinessException(
                "El nombre no puede superar los 150 caracteres"
            );
        }

        return nombreNormalizado;
    }

    //====================================
    //Validar descripción
    //====================================
    private String normalizarDescripcion(String descripcion) {

        if (descripcion == null || descripcion.isBlank()) {
            return null;
        }

        String descripcionNormalizada = descripcion.trim();

        if (descripcionNormalizada.length() > 1000) {
            throw new BusinessException(
                "La descripción no puede superar los 1000 caracteres"
            );
        }

        return descripcionNormalizada;
    }

    //====================================
    //Obtener entidad por ID
    //====================================
    private MotivoReintegroEntity obtenerEntidadPorId(Long id) {

        if (id == null || id <= 0) {
            throw new BusinessException(
                "El identificador del motivo es inválido"
            );
        }

        return motivoReintegroRepository.findById(id)
            .orElseThrow(() ->
                new BusinessException(
                    "Motivo de reintegro no encontrado"
                )
            );
    }

    //====================================
    //Convertir entidad a DTO
    //====================================
    @Override
    public ObtenerMotivoReintegroDTO toMap(
            MotivoReintegroEntity motivo) {

        ObtenerMotivoReintegroDTO dto =
            new ObtenerMotivoReintegroDTO();

        dto.setIdMotivoReintegro(motivo.getId());
        dto.setNombre(motivo.getNombre());
        dto.setDescripcion(motivo.getDescripcion());
        dto.setCausaBase(motivo.getCausaBase());
        dto.setEstado(motivo.getEstado());

        return dto;
    }
}
