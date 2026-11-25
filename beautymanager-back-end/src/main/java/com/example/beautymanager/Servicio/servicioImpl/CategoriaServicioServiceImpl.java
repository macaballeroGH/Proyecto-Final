package com.example.beautymanager.Servicio.servicioImpl;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.beautymanager.Modelo.DTO.ActualizarCategoriaServicioDTO;
import com.example.beautymanager.Modelo.DTO.CrearCategoriaServicioDTO;
import com.example.beautymanager.Modelo.DTO.ObtenerCategoriaServicioDTO;
import com.example.beautymanager.Modelo.DTO.ObtenerEspecialidadDTO;
import com.example.beautymanager.Modelo.Entidad.CategoriaServicioEntity;
import com.example.beautymanager.Modelo.Entidad.EspecialidadEntity;
import com.example.beautymanager.Modelo.Enums.EstadoCategoriaServicioEnums;
import com.example.beautymanager.Modelo.Enums.EstadoEspecialidadEnums;
import com.example.beautymanager.Repositorio.CategoriaServicioRepository;
import com.example.beautymanager.Repositorio.EspecialidadRepository;
import com.example.beautymanager.Servicio.CategoriaServicioService;
import com.example.beautymanager.exception.BusinessException;

@Service
@Transactional(readOnly = true)
public class CategoriaServicioServiceImpl implements CategoriaServicioService {

    private final CategoriaServicioRepository categoriaServicioRepository;
    private final EspecialidadRepository especialidadRepository;

    public CategoriaServicioServiceImpl(
            CategoriaServicioRepository categoriaServicioRepository,
            EspecialidadRepository especialidadRepository) {

        this.categoriaServicioRepository = categoriaServicioRepository;
        this.especialidadRepository = especialidadRepository;
    }

    //========================================
    //Resolver especialidades seleccionadas
    //========================================
    private Set<EspecialidadEntity> resolverEspecialidades(
            List<Long> especialidadesIds) {

        Set<EspecialidadEntity> resultado = new LinkedHashSet<>();

        if (especialidadesIds == null || especialidadesIds.isEmpty()) {
            return resultado;
        }

        Set<Long> idsUnicos = new LinkedHashSet<>(especialidadesIds);

        for (Long id : idsUnicos) {

            if (id == null || id <= 0) {
                throw new BusinessException(
                    "Los identificadores de especialidades son inválidos"
                );
            }
        }

        List<EspecialidadEntity> encontradas =
                especialidadRepository.findAllById(idsUnicos);

        Map<Long, EspecialidadEntity> especialidadesPorId =
                new HashMap<>();

        for (EspecialidadEntity especialidad : encontradas) {
            especialidadesPorId.put(
                especialidad.getId(),
                especialidad
            );
        }

        for (Long id : idsUnicos) {

            EspecialidadEntity especialidad =
                    especialidadesPorId.get(id);

            if (especialidad == null) {
                throw new BusinessException(
                    "No existe la especialidad con ID: " + id
                );
            }

            if (especialidad.getEstado() !=
                    EstadoEspecialidadEnums.ACTIVO) {

                throw new BusinessException(
                    "La especialidad "
                    + especialidad.getNombre()
                    + " no está activa"
                );
            }

            resultado.add(especialidad);
        }

        return resultado;
    }

    //========================================
    //Crear categoría
    //========================================
    @Override
    @Transactional
    public ObtenerCategoriaServicioDTO crearCategoria(
            CrearCategoriaServicioDTO crearCategoria) {

        if (crearCategoria == null) {
            throw new BusinessException(
                "La categoría no puede ser nula"
            );
        }

        CategoriaServicioEntity categoria =
                new CategoriaServicioEntity();

        categoria.setNombre(crearCategoria.getNombreCategoria());
        categoria.setDescripcion(crearCategoria.getDescripcion());
        categoria.setEstado(crearCategoria.getEstado());

        validarCategoria(categoria);

        categoria.setNombre(categoria.getNombre().trim());

        if (categoria.getDescripcion() != null) {
            categoria.setDescripcion(
                categoria.getDescripcion().trim()
            );
        }

        if (categoriaServicioRepository.existsByNombreIgnoreCase(
                categoria.getNombre())) {

            throw new BusinessException(
                "Ya existe una categoría con ese nombre"
            );
        }

        if (categoria.getEstado() == null) {
            categoria.setEstado(
                EstadoCategoriaServicioEnums.ACTIVA
            );
        }

        //========================================
        //Asignar especialidades
        //========================================
        if (crearCategoria.getEspecialidadesIds() != null) {

            Set<EspecialidadEntity> especialidades =
                    resolverEspecialidades(
                        crearCategoria.getEspecialidadesIds()
                    );

            categoria.getEspecialidades().addAll(especialidades);
        }

        return toMap(
            categoriaServicioRepository.save(categoria)
        );
    }

    //========================================
    //Actualizar categoría
    //========================================
    @Override
    @Transactional
    public ObtenerCategoriaServicioDTO actualizarCategoria(
            Long id,
            ActualizarCategoriaServicioDTO actualizarCategoria) {

        if (actualizarCategoria == null) {
            throw new BusinessException(
                "Los datos son obligatorios"
            );
        }

        CategoriaServicioEntity categoria =
                obtenerEntidadPorId(id);

        if (actualizarCategoria.getNombreCategoria() != null &&
                !actualizarCategoria.getNombreCategoria().isBlank()) {

            String nuevoNombre =
                    actualizarCategoria.getNombreCategoria().trim();

            if (!categoria.getNombre().equalsIgnoreCase(nuevoNombre) &&
                    categoriaServicioRepository
                        .existsByNombreIgnoreCase(nuevoNombre)) {

                throw new BusinessException(
                    "Ya existe una categoría con ese nombre"
                );
            }

            categoria.setNombre(nuevoNombre);
        }

        if (actualizarCategoria.getDescripcion() != null) {

            categoria.setDescripcion(
                actualizarCategoria.getDescripcion().trim()
            );
        }

        if (actualizarCategoria.getEstado() != null) {

            categoria.setEstado(
                actualizarCategoria.getEstado()
            );
        }

        validarCategoria(categoria);

        //========================================
        //Actualizar especialidades
        //========================================
        if (actualizarCategoria.getEspecialidadesIds() != null) {

            Set<EspecialidadEntity> nuevasEspecialidades =
                    resolverEspecialidades(
                        actualizarCategoria.getEspecialidadesIds()
                    );

            categoria.getEspecialidades().clear();

            categoria.getEspecialidades().addAll(
                nuevasEspecialidades
            );
        }

        return toMap(
            categoriaServicioRepository.save(categoria)
        );
    }

    //========================================
    //Eliminar categoría
    //========================================
    @Override
    @Transactional
    public void eliminarCategoria(Long id) {

        CategoriaServicioEntity categoria =
                obtenerEntidadPorId(id);

        if (categoria.getServicios() != null &&
                !categoria.getServicios().isEmpty()) {

            throw new BusinessException(
                "No se puede eliminar una categoría "
                + "que tiene servicios asociados"
            );
        }

        //Limpiar relaciones antes de eliminar
        categoria.getEspecialidades().clear();

        categoriaServicioRepository.delete(categoria);
    }

    //========================================
    //Obtener por ID
    //========================================
    @Override
    public ObtenerCategoriaServicioDTO obtenerPorId(Long id) {

        return toMap(
            categoriaServicioRepository.findById(id)
                .orElseThrow(() ->
                    new BusinessException(
                        "Categoría no encontrada"
                    )
                )
        );
    }

    //========================================
    //Listar todas
    //========================================
    @Override
    public List<ObtenerCategoriaServicioDTO> listarTodas() {

        return categoriaServicioRepository.findAll()
            .stream()
            .map(this::toMap)
            .toList();
    }

    //========================================
    //Listar activas
    //========================================
    @Override
    public List<ObtenerCategoriaServicioDTO> listarActivas() {

        return categoriaServicioRepository
            .findByEstado(EstadoCategoriaServicioEnums.ACTIVA)
            .stream()
            .map(this::toMap)
            .toList();
    }

    //========================================
    //Listar inactivas
    //========================================
    @Override
    public List<ObtenerCategoriaServicioDTO> listarInactivas() {

        return categoriaServicioRepository
            .findByEstado(EstadoCategoriaServicioEnums.INACTIVA)
            .stream()
            .map(this::toMap)
            .toList();
    }

    //========================================
    //Buscar por nombre
    //========================================
    @Override
    public List<ObtenerCategoriaServicioDTO> buscarPorNombre(
            String nombre) {

        if (nombre == null || nombre.isBlank()) {
            throw new BusinessException(
                "Debe ingresar un nombre"
            );
        }

        return categoriaServicioRepository
            .findByNombreContainingIgnoreCase(nombre.trim())
            .stream()
            .map(this::toMap)
            .toList();
    }

    //========================================
    //Buscar por descripción
    //========================================
    @Override
    public List<ObtenerCategoriaServicioDTO> buscarPorDescripcion(
            String descripcion) {

        if (descripcion == null || descripcion.isBlank()) {
            throw new BusinessException(
                "Debe ingresar una descripción"
            );
        }

        return categoriaServicioRepository
            .findByDescripcionContainingIgnoreCase(
                descripcion.trim()
            )
            .stream()
            .map(this::toMap)
            .toList();
    }

    //========================================
    //Validar categoría
    //========================================
    private void validarCategoria(
            CategoriaServicioEntity categoria) {

        if (categoria.getNombre() == null ||
                categoria.getNombre().isBlank()) {

            throw new BusinessException(
                "El nombre de la categoría es obligatorio"
            );
        }

        if (categoria.getNombre().length() > 150) {

            throw new BusinessException(
                "El nombre de la categoría no puede superar "
                + "los 150 caracteres"
            );
        }

        if (categoria.getDescripcion() != null &&
                categoria.getDescripcion().length() > 1000) {

            throw new BusinessException(
                "La descripción de la categoría no puede "
                + "superar los 1000 caracteres"
            );
        }
    }

    //========================================
    //Obtener entidad por ID
    //========================================
    private CategoriaServicioEntity obtenerEntidadPorId(
            Long id) {

        if (id == null || id <= 0) {
            throw new BusinessException(
                "ID de categoría inválido"
            );
        }

        return categoriaServicioRepository.findById(id)
            .orElseThrow(() ->
                new BusinessException(
                    "Categoría no encontrada"
                )
            );
    }

    //========================================
    //Convertir categoría a DTO
    //========================================
    @Override
    public ObtenerCategoriaServicioDTO toMap(
            CategoriaServicioEntity categoria) {

        ObtenerCategoriaServicioDTO dto =
                new ObtenerCategoriaServicioDTO();

        dto.setIdCategoria(categoria.getId());
        dto.setNombreCategoria(categoria.getNombre());
        dto.setDescripcion(categoria.getDescripcion());
        dto.setEstado(categoria.getEstado());

        //========================================
        //Mapear especialidades
        //========================================
        List<ObtenerEspecialidadDTO> especialidades =
                new ArrayList<>();

        if (categoria.getEspecialidades() != null) {

            for (EspecialidadEntity especialidad :
                    categoria.getEspecialidades()) {

                ObtenerEspecialidadDTO especialidadDTO =
                        new ObtenerEspecialidadDTO();

                especialidadDTO.setId(especialidad.getId());
                especialidadDTO.setNombre(
                    especialidad.getNombre()
                );
                especialidadDTO.setDescripcion(
                    especialidad.getDescripcion()
                );
                especialidadDTO.setEstado(
                    especialidad.getEstado()
                );

                especialidades.add(especialidadDTO);
            }
        }

        especialidades.sort(
            Comparator.comparing(
                ObtenerEspecialidadDTO::getNombre,
                String.CASE_INSENSITIVE_ORDER
            )
        );

        dto.setEspecialidades(especialidades);

        return dto;
    }
}
