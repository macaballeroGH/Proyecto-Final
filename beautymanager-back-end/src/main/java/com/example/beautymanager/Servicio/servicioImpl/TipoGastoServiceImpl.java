package com.example.beautymanager.Servicio.servicioImpl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.beautymanager.Modelo.DTO.ActualizarTipoGastoDTO;
import com.example.beautymanager.Modelo.DTO.CrearTipoGastoDTO;
import com.example.beautymanager.Modelo.DTO.ObtenerTipoGastoDTO;
import com.example.beautymanager.Modelo.Entidad.TipoGastoEntity;
import com.example.beautymanager.Modelo.Enums.EstadoTipoGastoEnums;
import com.example.beautymanager.Repositorio.MovimientoFinanzasRepository;
import com.example.beautymanager.Repositorio.TipoGastoRepository;
import com.example.beautymanager.Servicio.TipoGastoService;
import com.example.beautymanager.exception.BusinessException;

@Service
public class TipoGastoServiceImpl implements TipoGastoService {
    
    private final TipoGastoRepository tipoGastoRepository;
    private final MovimientoFinanzasRepository movimientoFinanzasRepository;

    public TipoGastoServiceImpl(
            TipoGastoRepository tipoGastoRepository,
            MovimientoFinanzasRepository movimientoFinanzasRepository) {

        this.tipoGastoRepository = tipoGastoRepository;
        this.movimientoFinanzasRepository = movimientoFinanzasRepository;
    }

    //==================================
    //Validar nombre
    //==================================
    private String validarNombre(String nombre) {

        if (nombre == null || nombre.isBlank()) {
            throw new BusinessException(
                "El nombre del tipo de gasto es obligatorio"
            );
        }

        String limpio = nombre.trim();

        if (limpio.length() > 150) {
            throw new BusinessException(
                "El nombre no puede superar los 150 caracteres"
            );
        }

        return limpio;
    }

    //==================================
    //Validar descripción
    //==================================
    private String validarDescripcion(String descripcion) {

        if (descripcion == null) {
            return null;
        }

        String limpia = descripcion.trim();

        if (limpia.length() > 500) {
            throw new BusinessException(
                "La descripción no puede superar los 500 caracteres"
            );
        }

        return limpia;
    }

    //==================================
    //Obtener entidad
    //==================================
    private TipoGastoEntity obtenerEntidad(Long id) {

        if (id == null || id <= 0) {
            throw new BusinessException(
                "ID de tipo de gasto inválido"
            );
        }

        return tipoGastoRepository.findById(id)
            .orElseThrow(() ->
                new BusinessException(
                    "Tipo de gasto no encontrado"
                )
            );
    }

    //==================================
    //Crear
    //==================================
    @Override
    @Transactional
    public ObtenerTipoGastoDTO crearTipoGasto(
            CrearTipoGastoDTO datos) {

        if (datos == null) {
            throw new BusinessException(
                "Los datos son obligatorios"
            );
        }

        String nombre = validarNombre(
            datos.getNombreGasto()
        );

        if (tipoGastoRepository.existsByNombreGastoIgnoreCase(nombre)) {
            throw new BusinessException(
                "Ya existe un tipo de gasto con ese nombre"
            );
        }

        TipoGastoEntity entidad = new TipoGastoEntity();

        entidad.setNombreGasto(nombre);
        entidad.setDescripcion(
            validarDescripcion(datos.getDescripcion())
        );
        entidad.setEstado(EstadoTipoGastoEnums.ACTIVO);

        return toMap(tipoGastoRepository.save(entidad));
    }

    //==================================
    //Actualizar
    //==================================
    @Override
    @Transactional
    public ObtenerTipoGastoDTO actualizarTipoGasto(
            Long id,
            ActualizarTipoGastoDTO datos) {

        if (datos == null) {
            throw new BusinessException(
                "Los datos son obligatorios"
            );
        }

        TipoGastoEntity entidad = obtenerEntidad(id);

        if (datos.getNombreGasto() != null) {

            String nombre = validarNombre(
                datos.getNombreGasto()
            );

            if (tipoGastoRepository
                    .existsByNombreGastoIgnoreCaseAndIdNot(
                        nombre,
                        id
                    )) {

                throw new BusinessException(
                    "Ya existe otro tipo de gasto con ese nombre"
                );
            }

            entidad.setNombreGasto(nombre);
        }

        if (datos.getDescripcion() != null) {
            entidad.setDescripcion(
                validarDescripcion(datos.getDescripcion())
            );
        }

        if (datos.getEstado() != null) {
            entidad.setEstado(datos.getEstado());
        }

        return toMap(tipoGastoRepository.save(entidad));
    }

    //==================================
    //Eliminar
    //==================================
    @Override
    @Transactional
    public void eliminarTipoGasto(Long id) {

        TipoGastoEntity entidad = obtenerEntidad(id);

        if (movimientoFinanzasRepository.existsByTipoGastoId(id)) {
            throw new BusinessException(
                "No se puede eliminar este tipo de gasto "
                + "porque tiene movimientos asociados. "
                + "Podés desactivarlo."
            );
        }

        tipoGastoRepository.delete(entidad);
    }

    //==================================
    //Buscar por ID
    //==================================
    @Override
    public ObtenerTipoGastoDTO buscarPorId(Long id) {
        return toMap(obtenerEntidad(id));
    }

    //==================================
    //Listar todos
    //==================================
    @Override
    public List<ObtenerTipoGastoDTO> listarTodos() {

        return tipoGastoRepository.findAll()
            .stream()
            .map(this::toMap)
            .toList();
    }

    //==================================
    //Listar ordenados
    //==================================
    @Override
    public List<ObtenerTipoGastoDTO> listarOrdenados() {

        return tipoGastoRepository.findAllByOrderByNombreGastoAsc()
            .stream()
            .map(this::toMap)
            .toList();
    }

    //==================================
    //Buscar por nombre
    //==================================
    @Override
    public List<ObtenerTipoGastoDTO> buscarPorNombre(
            String nombre) {

        if (nombre == null || nombre.isBlank()) {
            throw new BusinessException(
                "Debe ingresar un nombre"
            );
        }

        return tipoGastoRepository
            .findByNombreGastoContainingIgnoreCase(nombre.trim())
            .stream()
            .map(this::toMap)
            .toList();
    }

    //==================================
    //Buscar por descripción
    //==================================
    @Override
    public List<ObtenerTipoGastoDTO> buscarPorDescripcion(
            String descripcion) {

        if (descripcion == null || descripcion.isBlank()) {
            throw new BusinessException(
                "Debe ingresar una descripción"
            );
        }

        return tipoGastoRepository
            .findByDescripcionContainingIgnoreCase(descripcion.trim())
            .stream()
            .map(this::toMap)
            .toList();
    }

    //==================================
    //Verificar existencia
    //==================================
    @Override
    public boolean existePorNombre(String nombre) {

        if (nombre == null || nombre.isBlank()) {
            return false;
        }

        return tipoGastoRepository.existsByNombreGastoIgnoreCase(
            nombre.trim()
        );
    }

    //==================================
    //Convertir a DTO
    //==================================
    @Override
    public ObtenerTipoGastoDTO toMap(
            TipoGastoEntity entidad) {

        ObtenerTipoGastoDTO dto = new ObtenerTipoGastoDTO();

        dto.setIdTipoGasto(entidad.getId());
        dto.setNombreGasto(entidad.getNombreGasto());
        dto.setDescripcion(entidad.getDescripcion());
        dto.setEstado(entidad.getEstado());

        long cantidad = movimientoFinanzasRepository
            .countByTipoGastoId(entidad.getId());

        dto.setCantidadMovimientos(
            Math.toIntExact(cantidad)
        );

        return dto;
    }
}
