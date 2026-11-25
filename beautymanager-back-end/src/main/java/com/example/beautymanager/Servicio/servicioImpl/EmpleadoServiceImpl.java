package com.example.beautymanager.Servicio.servicioImpl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.beautymanager.Modelo.DTO.ActualizarEmpleadoDTO;
import com.example.beautymanager.Modelo.DTO.CrearEmpleadoDTO;
import com.example.beautymanager.Modelo.DTO.CrearHorarioEmpleadoDTO;
import com.example.beautymanager.Modelo.DTO.ObtenerEmpleadoDTO;
import com.example.beautymanager.Modelo.DTO.ObtenerEspecialidadDTO;
import com.example.beautymanager.Modelo.Entidad.EmpleadoEntity;
import com.example.beautymanager.Modelo.Entidad.EspecialidadEntity;
import com.example.beautymanager.Modelo.Entidad.RolEntity;
import com.example.beautymanager.Modelo.Entidad.UsuarioEntity;
import com.example.beautymanager.Modelo.Enums.CarpetaArchivoEnums;
import com.example.beautymanager.Modelo.Enums.EspecialidadEmpleadoEnums;
import com.example.beautymanager.Modelo.Enums.EstadoEmpleadoEnums;
import com.example.beautymanager.Modelo.Enums.EstadoEspecialidadEnums;
import com.example.beautymanager.Modelo.Enums.EstadoUsuarioEnums;
import com.example.beautymanager.Modelo.Enums.RolesEnums;
import com.example.beautymanager.Repositorio.EmpleadoRepository;
import com.example.beautymanager.Repositorio.EspecialidadRepository;
import com.example.beautymanager.Repositorio.RolRepository;
import com.example.beautymanager.Repositorio.UsuarioRepository;
import com.example.beautymanager.Servicio.ArchivoService;
import com.example.beautymanager.Servicio.AuditoriaService;
import com.example.beautymanager.Servicio.EmpleadoService;
import com.example.beautymanager.Servicio.HorarioEmpleadoService;
import com.example.beautymanager.exception.BusinessException;

@Service
public class EmpleadoServiceImpl implements EmpleadoService {

    private final EmpleadoRepository empleadoRepository;
    private final EspecialidadRepository especialidadRepository;
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final HorarioEmpleadoService horarioEmpleadoService;
    private final ArchivoService archivoService;
    private final AuditoriaService auditoriaService;

    public EmpleadoServiceImpl(
            EmpleadoRepository empleadoRepository,
            EspecialidadRepository especialidadRepository,
            UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder,
            HorarioEmpleadoService horarioEmpleadoService,
            ArchivoService archivoService, AuditoriaService auditoriaService) {

        this.empleadoRepository = empleadoRepository;
        this.especialidadRepository = especialidadRepository;
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.horarioEmpleadoService = horarioEmpleadoService;
        this.archivoService = archivoService;
        this.auditoriaService = auditoriaService;
    }

    //===================================
    // Resolver especialidades por IDs
    //===================================
    private Set<EspecialidadEntity> resolverEspecialidades(
            List<Long> ids) {

        if (ids == null || ids.isEmpty()) {
            throw new BusinessException(
                    "Debe seleccionar al menos una especialidad");
        }

        Set<Long> idsUnicos = new LinkedHashSet<>(ids);

        for (Long id : idsUnicos) {
            if (id == null || id <= 0) {
                throw new BusinessException(
                        "Los IDs de especialidades deben ser válidos");
            }
        }

        List<EspecialidadEntity> encontradas =
                especialidadRepository.findAllById(idsUnicos);

        Map<Long, EspecialidadEntity> porId = new HashMap<>();

        for (EspecialidadEntity especialidad : encontradas) {
            porId.put(especialidad.getId(), especialidad);
        }

        Set<EspecialidadEntity> resultado = new LinkedHashSet<>();

        for (Long id : idsUnicos) {

            EspecialidadEntity especialidad = porId.get(id);

            if (especialidad == null) {
                throw new BusinessException(
                        "Especialidad no encontrada: " + id);
            }

            if (especialidad.getEstado()
                    != EstadoEspecialidadEnums.ACTIVO) {

                throw new BusinessException(
                        "La especialidad " + especialidad.getNombre()
                        + " está inactiva");
            }

            resultado.add(especialidad);
        }

        return resultado;
    }

    //===================================
    // Compatibilidad con enum anterior
    //===================================
    private Set<EspecialidadEntity> resolverEspecialidadAnterior(
            EspecialidadEmpleadoEnums especialidadAnterior) {

        if (especialidadAnterior == null) {
            throw new BusinessException(
                    "Debe seleccionar al menos una especialidad");
        }

        EspecialidadEntity especialidad = especialidadRepository
                .findByCodigoLegado(especialidadAnterior.name())
                .orElseThrow(() -> new BusinessException(
                        "La especialidad anterior no fue migrada"));

        if (especialidad.getEstado()
                != EstadoEspecialidadEnums.ACTIVO) {

            throw new BusinessException(
                    "La especialidad está inactiva");
        }

        Set<EspecialidadEntity> resultado = new LinkedHashSet<>();
        resultado.add(especialidad);

        return resultado;
    }

    //===================================
    // Compatibilidad temporal con MySQL
    //===================================
    private EspecialidadEmpleadoEnums obtenerEspecialidadLegada(
            Set<EspecialidadEntity> especialidades) {

        for (EspecialidadEntity especialidad : especialidades) {

            String codigo = especialidad.getCodigoLegado();

            if (codigo != null) {
                try {
                    return EspecialidadEmpleadoEnums.valueOf(codigo);
                } catch (IllegalArgumentException ex) {
                    // Continuar buscando una especialidad original.
                }
            }
        }

        throw new BusinessException(
                "Durante la migración debe seleccionar al menos "
                + "una de las especialidades originales");
    }

    //===================================
    // Seleccionar especialidades
    //===================================
    private Set<EspecialidadEntity> seleccionarEspecialidades(
            List<Long> ids,
            EspecialidadEmpleadoEnums especialidadAnterior) {

        if (ids != null) {
            return resolverEspecialidades(ids);
        }

        return resolverEspecialidadAnterior(especialidadAnterior);
    }

    //===================================
    // Crear empleado
    //===================================
    @Override
    @Transactional
    public ObtenerEmpleadoDTO crearEmpleado(CrearEmpleadoDTO crearEmpleado) {

        if (crearEmpleado == null) {
            throw new BusinessException(
                    "El empleado no puede ser nulo");
        }

        if (crearEmpleado.getNombre() == null
                || crearEmpleado.getNombre().isBlank()) {
            throw new BusinessException("El nombre es obligatorio");
        }

        if (crearEmpleado.getApellido() == null
                || crearEmpleado.getApellido().isBlank()) {
            throw new BusinessException("El apellido es obligatorio");
        }

        if (crearEmpleado.getEmail() == null
                || crearEmpleado.getEmail().isBlank()) {
            throw new BusinessException("El email es obligatorio");
        }

        String email = crearEmpleado.getEmail().trim().toLowerCase();

        if (usuarioRepository.existsByEmail(email)) {
            throw new BusinessException(
                    "Ya existe un usuario con ese email");
        }

        if (crearEmpleado.getPassword() == null
                || crearEmpleado.getPassword().isBlank()) {
            throw new BusinessException(
                    "La contraseña es obligatoria");
        }

        if (crearEmpleado.getTelefono() == null
                || crearEmpleado.getTelefono().isBlank()) {
            throw new BusinessException(
                    "El teléfono es obligatorio");
        }

        Set<EspecialidadEntity> especialidades =
                seleccionarEspecialidades(
                        crearEmpleado.getEspecialidadesIds(),
                        crearEmpleado.getEspecialidad());

        EspecialidadEmpleadoEnums especialidadLegada =
                obtenerEspecialidadLegada(especialidades);

        RolEntity rol = rolRepository
                .findByNombre(RolesEnums.EMPLEADO)
                .orElseThrow(() -> new BusinessException(
                        "Rol EMPLEADO no encontrado"));

        UsuarioEntity usuario = new UsuarioEntity();

        usuario.setNombre(crearEmpleado.getNombre().trim());
        usuario.setApellido(crearEmpleado.getApellido().trim());
        usuario.setEmail(email);
        usuario.setTelefono(crearEmpleado.getTelefono().trim());
        usuario.setPassword(
                passwordEncoder.encode(crearEmpleado.getPassword()));
        usuario.setRol(rol);
        usuario.setEstadoUsuario(EstadoUsuarioEnums.ACTIVO);

        usuario = usuarioRepository.save(usuario);

        EmpleadoEntity empleado = new EmpleadoEntity();

        empleado.setUsuario(usuario);
        empleado.setEspecialidad(especialidadLegada);
        empleado.setEspecialidades(especialidades);
        empleado.setEstadoEmpleado(EstadoEmpleadoEnums.ACTIVO);
        empleado.setFechaAlta(LocalDateTime.now());

        empleado = empleadoRepository.save(empleado);

        if (crearEmpleado.getHorarios() != null) {

            for (CrearHorarioEmpleadoDTO horario :
                    crearEmpleado.getHorarios()) {

                horarioEmpleadoService.crearHorario(
                        empleado.getId(), horario);
            }
        }

        
        //====================================
        //Confirmar persistencia
        //====================================

        empleadoRepository.flush();

        //====================================
        //Registrar auditoría de creación
        //====================================

        auditoriaService.registrarCambioSesion(
            "CREAR_EMPLEADO",
            "empleado",
            empleado.getId(),
            "Se creó la empleada: "
                + usuario.getNombre()
                + " "
                + usuario.getApellido(),
            Map.of(),
            Map.of(
                "especialidadesIds",
                especialidadesAuditables(empleado),
                "estadoEmpleado",
                empleado.getEstadoEmpleado().name(),
                "email",
                usuario.getEmail()
            )
        );

        return buscarPorId(empleado.getId());

    }

    //===================================
    // Actualizar empleado
    //===================================
    @Override
    @Transactional
    public ObtenerEmpleadoDTO actualizarEmpleado(Long id, ActualizarEmpleadoDTO actualizarEmpleado) {

        if (actualizarEmpleado == null) {
            throw new BusinessException(
                "Datos inválidos"
            );
        }

        EmpleadoEntity existente =
            empleadoRepository.findById(id)
                .orElseThrow(() ->
                    new BusinessException(
                        "Empleado no encontrado"
                    )
                );

        //====================================
        //Datos anteriores
        //====================================

        String especialidadesAnteriores =
            especialidadesAuditables(existente);

        Map<String, Object> estadoAnterior =
            estadoAuditable(existente);

        //====================================
        //Actualizar especialidades
        //====================================

        if (
            actualizarEmpleado.getEspecialidadesIds() != null ||
            actualizarEmpleado.getEspecialidad() != null
        ) {

            Set<EspecialidadEntity> especialidades =
                seleccionarEspecialidades(
                    actualizarEmpleado.getEspecialidadesIds(),
                    actualizarEmpleado.getEspecialidad()
                );

            EspecialidadEmpleadoEnums especialidadLegada =
                obtenerEspecialidadLegada(especialidades);

            existente.setEspecialidad(
                especialidadLegada
            );

            existente.setEspecialidades(
                especialidades
            );
        }

        //====================================
        //Actualizar estado laboral
        //====================================

        if (
            actualizarEmpleado.getEstadoEmpleado() != null
        ) {

            actualizarEstadoLaboral(
                existente,
                actualizarEmpleado.getEstadoEmpleado()
            );
        }

        //====================================
        //Guardar
        //====================================

        EmpleadoEntity guardado =
            empleadoRepository.save(existente);

        //====================================
        //Auditar especialidades
        //====================================

        String especialidadesNuevas =
            especialidadesAuditables(guardado);

        if (
            !especialidadesAnteriores.equals(
                especialidadesNuevas
            )
        ) {

            auditoriaService.registrarCambioSesion(
                "ACTUALIZAR_ESPECIALIDADES_EMPLEADA",
                "empleado",
                guardado.getId(),
                "Se modificaron las especialidades de: "
                    + guardado.getUsuario().getNombre()
                    + " "
                    + guardado.getUsuario().getApellido(),
                Map.of(
                    "especialidadesIds",
                    especialidadesAnteriores
                ),
                Map.of(
                    "especialidadesIds",
                    especialidadesNuevas
                )
            );
        }

        //====================================
        //Auditar cambios de estado
        //====================================

        auditoriaService.registrarCambioSesion(
            "ACTUALIZAR_ESTADO_EMPLEADO",
            "empleado",
            guardado.getId(),
            "Se actualizó el estado laboral de: "
                + guardado.getUsuario().getNombre()
                + " "
                + guardado.getUsuario().getApellido(),
            estadoAnterior,
            estadoAuditable(guardado)
        );

        return toMap(guardado);
    }

    //===================================
    // Actualizar estado laboral
    //===================================
    private void actualizarEstadoLaboral(
            EmpleadoEntity empleado,
            EstadoEmpleadoEnums nuevoEstado) {

        if (empleado.getFechaBaja() != null) {
            throw new BusinessException(
                    "No se puede modificar el estado "
                    + "de un empleado dado de baja");
        }

        empleado.setEstadoEmpleado(nuevoEstado);

        UsuarioEntity usuario = empleado.getUsuario();

        if (nuevoEstado == EstadoEmpleadoEnums.INACTIVO) {
            usuario.setEstadoUsuario(EstadoUsuarioEnums.INACTIVO);
        } else {
            usuario.setEstadoUsuario(EstadoUsuarioEnums.ACTIVO);
        }
    }

    //===================================
    // Eliminar empleado (baja lógica)
    //===================================
    @Override
    @Transactional
    public void eliminarEmpleado(Long id) {

        EmpleadoEntity empleado = empleadoRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        "Empleado no encontrado"));

        ejecutarBajaLogica(empleado);
    }

    //===================================
    // Buscar por ID
    //===================================
    @Override
    @Transactional(readOnly = true)
    public ObtenerEmpleadoDTO buscarPorId(Long id) {

        return toMap(empleadoRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        "Empleado no encontrado")));
    }

    //===================================
    // Listar empleados
    //===================================
    @Override
    @Transactional(readOnly = true)
    public List<ObtenerEmpleadoDTO> listarTodos() {

        return empleadoRepository.findByFechaBajaIsNull()
                .stream()
                .map(this::toMap)
                .toList();
    }

    //===================================
    // Buscar por especialidad anterior
    // incluyendo especialidades secundarias
    //===================================
    @Override
    @Transactional(readOnly = true)
    public List<ObtenerEmpleadoDTO> buscarPorEspecialidad(
            EspecialidadEmpleadoEnums especialidad) {

        return empleadoRepository.findByFechaBajaIsNull()
                .stream()
                .filter(e -> tieneEspecialidad(e, especialidad))
                .map(this::toMap)
                .toList();
    }

    //===================================
    // Buscar por estado
    //===================================
    @Override
    @Transactional(readOnly = true)
    public List<ObtenerEmpleadoDTO> buscarPorEstado(
            EstadoEmpleadoEnums estadoEmpleado) {

        return empleadoRepository.findByEstadoEmpleado(estadoEmpleado)
                .stream()
                .filter(e -> e.getFechaBaja() == null)
                .map(this::toMap)
                .toList();
    }

    //===================================
    // Buscar por especialidad y estado
    //===================================
    @Override
    @Transactional(readOnly = true)
    public List<ObtenerEmpleadoDTO> buscarPorEspecialidadAndEstado(
            EspecialidadEmpleadoEnums especialidad,
            EstadoEmpleadoEnums estadoEmpleado) {

        return empleadoRepository.findByEstadoEmpleado(estadoEmpleado)
                .stream()
                .filter(e -> e.getFechaBaja() == null)
                .filter(e -> tieneEspecialidad(e, especialidad))
                .map(this::toMap)
                .toList();
    }

    //===================================
    // Comprobar especialidad
    //===================================
    private boolean tieneEspecialidad(
            EmpleadoEntity empleado,
            EspecialidadEmpleadoEnums especialidad) {

        if (especialidad == null) {
            return false;
        }

        return empleado.getEspecialidades().stream()
                .anyMatch(e -> especialidad.name()
                        .equals(e.getCodigoLegado()));
    }

    //===================================
    // Buscar por email
    //===================================
    @Override
    @Transactional(readOnly = true)
    public ObtenerEmpleadoDTO buscarPorEmail(String email) {

        return toMap(empleadoRepository.findByUsuario_Email(email)
                .orElseThrow(() -> new BusinessException(
                        "Empleado no encontrado")));
    }

    //===================================
    // Buscar por usuario
    //===================================
    @Override
    @Transactional(readOnly = true)
    public ObtenerEmpleadoDTO buscarPorUsuarioId(Long idUsuario) {

        return toMap(empleadoRepository.findByUsuario_Id(idUsuario)
                .orElseThrow(() -> new BusinessException(
                        "Empleado no encontrado")));
    }

    //===================================
    // Existe por usuario
    //===================================
    @Override
    public boolean existePorUsuario(Long idUsuario) {

        return empleadoRepository.existsByUsuario_Id(idUsuario);
    }

    //===================================
    // Cambiar estado
    //===================================
    @Override
    @Transactional
    public ObtenerEmpleadoDTO cambiarEstado(
            Long idEmpleado, EstadoEmpleadoEnums nuevoEstado) {

        if (nuevoEstado == null) {
            throw new BusinessException(
                "El estado es obligatorio"
            );
        }

        EmpleadoEntity empleado =
            empleadoRepository.findById(idEmpleado)
                .orElseThrow(() ->
                    new BusinessException(
                        "Empleado no encontrado"
                    )
                );

        Map<String, Object> anteriores =
            estadoAuditable(empleado);

        actualizarEstadoLaboral(
            empleado,
            nuevoEstado
        );

        EmpleadoEntity guardado =
            empleadoRepository.save(empleado);

        auditoriaService.registrarCambioSesion(
            "ACTUALIZAR_ESTADO_EMPLEADO",
            "empleado",
            guardado.getId(),
            "Se modificó el estado de la empleada: "
                + guardado.getUsuario().getNombre()
                + " "
                + guardado.getUsuario().getApellido(),
            anteriores,
            estadoAuditable(guardado)
        );

        return toMap(guardado);
    }

    //===================================
    // Dar de baja
    //===================================
    @Override
    @Transactional
    public ObtenerEmpleadoDTO darDeBaja(Long idEmpleado) {

        EmpleadoEntity empleado = empleadoRepository.findById(idEmpleado)
                .orElseThrow(() -> new BusinessException(
                        "Empleado no encontrado"));

        return ejecutarBajaLogica(empleado);
    }

    private ObtenerEmpleadoDTO ejecutarBajaLogica(
            EmpleadoEntity empleado) {

        //====================================
        //Guardar estado anterior
        //====================================

        Map<String, Object> anteriores =
            estadoAuditable(empleado);

        //====================================
        //Desactivar empleada
        //====================================

        empleado.setEstadoEmpleado(
            EstadoEmpleadoEnums.INACTIVO
        );

        if (empleado.getFechaBaja() == null) {

            empleado.setFechaBaja(
                LocalDateTime.now()
            );
        }

        //====================================
        //Desactivar cuenta de usuaria
        //====================================

        UsuarioEntity usuario =
            empleado.getUsuario();

        usuario.setEstadoUsuario(
            EstadoUsuarioEnums.INACTIVO
        );

        //====================================
        //Guardar
        //====================================

        EmpleadoEntity guardado =
            empleadoRepository.save(empleado);

        //====================================
        //Auditar baja lógica
        //====================================

        auditoriaService.registrarCambioSesion(
            "DAR_BAJA_EMPLEADO",
            "empleado",
            guardado.getId(),
            "Se dio de baja a la empleada: "
                + usuario.getNombre()
                + " "
                + usuario.getApellido(),
            anteriores,
            estadoAuditable(guardado)
        );

        return toMap(guardado);
    }

    //===================================
    // Reactivar empleado
    //===================================
    @Override
    @Transactional
    public ObtenerEmpleadoDTO reactivarEmpleado(Long idEmpleado) {

        EmpleadoEntity empleado =
            empleadoRepository.findById(idEmpleado)
                .orElseThrow(() ->
                    new BusinessException(
                        "Empleado no encontrado"
                    )
                );

        //====================================
        //Guardar estado anterior
        //====================================

        Map<String, Object> anteriores =
            estadoAuditable(empleado);

        //====================================
        //Reactivar empleada
        //====================================

        empleado.setEstadoEmpleado(
            EstadoEmpleadoEnums.ACTIVO
        );

        empleado.setFechaBaja(null);

        empleado.getUsuario().setEstadoUsuario(
            EstadoUsuarioEnums.ACTIVO
        );

        //====================================
        //Guardar
        //====================================

        EmpleadoEntity guardado =
            empleadoRepository.save(empleado);

        //====================================
        //Registrar auditoría
        //====================================

        auditoriaService.registrarCambioSesion(
            "REACTIVAR_EMPLEADO",
            "empleado",
            guardado.getId(),
            "Se reactivó a la empleada: "
                + guardado.getUsuario().getNombre()
                + " "
                + guardado.getUsuario().getApellido(),
            anteriores,
            estadoAuditable(guardado)
        );

        return toMap(guardado);
    }

    //===================================
    // Empleados activos
    //===================================
    @Override
    @Transactional(readOnly = true)
    public List<ObtenerEmpleadoDTO> empleadosActivos() {

        return empleadoRepository
                .findByEstadoEmpleado(EstadoEmpleadoEnums.ACTIVO)
                .stream()
                .filter(e -> e.getFechaBaja() == null)
                .map(this::toMap)
                .toList();
    }

    //===================================
    // Empleados inactivos
    //===================================
    @Override
    @Transactional(readOnly = true)
    public List<ObtenerEmpleadoDTO> empleadosInactivos() {

        return empleadoRepository.findByFechaBajaIsNotNull()
                .stream()
                .map(this::toMap)
                .toList();
    }

    //===================================
    // Altas entre fechas
    //===================================
    @Override
    @Transactional(readOnly = true)
    public List<ObtenerEmpleadoDTO> altasEntreFechas(
            LocalDateTime inicio, LocalDateTime fin) {

        return empleadoRepository.findByFechaAltaBetween(inicio, fin)
                .stream()
                .map(this::toMap)
                .toList();
    }

    //===================================
    // Bajas entre fechas
    //===================================
    @Override
    @Transactional(readOnly = true)
    public List<ObtenerEmpleadoDTO> bajasEntreFechas(
            LocalDateTime inicio, LocalDateTime fin) {

        return empleadoRepository.findByFechaBajaBetween(inicio, fin)
                .stream()
                .map(this::toMap)
                .toList();
    }

    //===================================
    // Mapear empleado a DTO
    //===================================
    @Override
    public ObtenerEmpleadoDTO toMap(EmpleadoEntity empleado) {

        ObtenerEmpleadoDTO dto = new ObtenerEmpleadoDTO();

        dto.setIdEmpleado(empleado.getId());

        // Usuario
        UsuarioEntity usuario = empleado.getUsuario();

        dto.setIdUsuario(usuario.getId());
        dto.setNombre(usuario.getNombre());
        dto.setApellido(usuario.getApellido());
        dto.setEmail(usuario.getEmail());
        dto.setTelefono(usuario.getTelefono());

        String fotoPerfil = usuario.getFotoPerfil();

        dto.setFotoPerfil(
                fotoPerfil == null || fotoPerfil.isBlank()
                        ? null
                        : archivoService.obtenerRutaArchivo(
                                fotoPerfil, CarpetaArchivoEnums.PERFILES));

        dto.setEstadoUsuario(usuario.getEstadoUsuario());

        // Empleado
        dto.setEspecialidad(empleado.getEspecialidad());
        dto.setFechaAlta(empleado.getFechaAlta());
        dto.setFechaBaja(empleado.getFechaBaja());
        dto.setEstadoEmpleado(empleado.getEstadoEmpleado());

        // Especialidades múltiples
        List<ObtenerEspecialidadDTO> especialidades = new ArrayList<>();

        for (EspecialidadEntity especialidad :
                empleado.getEspecialidades()) {

            ObtenerEspecialidadDTO especialidadDTO =
                    new ObtenerEspecialidadDTO();

            especialidadDTO.setId(especialidad.getId());
            especialidadDTO.setNombre(especialidad.getNombre());
            especialidadDTO.setDescripcion(
                    especialidad.getDescripcion());
            especialidadDTO.setEstado(especialidad.getEstado());

            especialidades.add(especialidadDTO);
        }

        especialidades.sort(
                Comparator.comparing(ObtenerEspecialidadDTO::getNombre));

        dto.setEspecialidades(especialidades);

        // Horarios
        if (empleado.getHorarios() != null) {

            List<CrearHorarioEmpleadoDTO> horarios =
                    empleado.getHorarios().stream()
                            .map(horario -> {

                                CrearHorarioEmpleadoDTO horarioDTO =
                                        new CrearHorarioEmpleadoDTO();

                                horarioDTO.setDiaSemana(
                                        horario.getDiaSemana());

                                horarioDTO.setHoraInicio(
                                        horario.getHoraInicio());

                                horarioDTO.setHoraFin(
                                        horario.getHoraFin());

                                return horarioDTO;
                            })
                            .toList();

            dto.setHorarios(horarios);
        }

        return dto;
    }


    //========================================
    //Especialidades para auditoría
    //========================================

    private String especialidadesAuditables(
        EmpleadoEntity empleado
    ) {

        if (empleado.getEspecialidades() == null) {
            return "";
        }

        return empleado.getEspecialidades()
            .stream()
            .map(especialidad ->
                String.valueOf(especialidad.getId())
            )
            .sorted()
            .collect(Collectors.joining(", "));
    }


    //========================================
    //Estado de empleada para auditoría
    //========================================

    private Map<String, Object> estadoAuditable(
        EmpleadoEntity empleado
    ) {

        Map<String, Object> datos =
            new LinkedHashMap<>();

        datos.put(
            "estadoEmpleado",
            empleado.getEstadoEmpleado()
        );

        datos.put(
            "estadoUsuario",
            empleado.getUsuario().getEstadoUsuario()
        );

        datos.put(
            "fechaBaja",
            empleado.getFechaBaja()
        );

        return datos;
    }

}
