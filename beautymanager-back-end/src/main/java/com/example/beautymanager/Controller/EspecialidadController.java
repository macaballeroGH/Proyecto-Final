package com.example.beautymanager.Controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.beautymanager.Modelo.DTO.ActualizarEspecialidadDTO;
import com.example.beautymanager.Modelo.DTO.CrearEspecialidadDTO;
import com.example.beautymanager.Modelo.DTO.ObtenerEspecialidadDTO;
import com.example.beautymanager.Servicio.EspecialidadService;

@RestController
@RequestMapping("/especialidades")
@PreAuthorize("hasRole('ADMIN')")
public class EspecialidadController {

    private final EspecialidadService especialidadService;

    public EspecialidadController(
            EspecialidadService especialidadService) {

        this.especialidadService = especialidadService;
    }

    //========================
    //Crear
    //========================
    @PostMapping("/crear")
    public ResponseEntity<ObtenerEspecialidadDTO> crear(
            @RequestBody CrearEspecialidadDTO datos) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(especialidadService.crearEspecialidad(datos));
    }

    //========================
    //Actualizar
    //========================
    @PutMapping("/actualizar/{id}")
    public ResponseEntity<ObtenerEspecialidadDTO> actualizar(
            @PathVariable Long id,
            @RequestBody ActualizarEspecialidadDTO datos) {

        return ResponseEntity.ok(
                especialidadService.actualizarEspecialidad(id, datos));
    }

    //========================
    //Buscar por ID
    //========================
    @GetMapping("/id/{id}")
    public ResponseEntity<ObtenerEspecialidadDTO> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                especialidadService.buscarPorId(id));
    }

    //========================
    //Listar todas
    //========================
    @GetMapping("/listar")
    public ResponseEntity<List<ObtenerEspecialidadDTO>> listarTodas() {

        return ResponseEntity.ok(
                especialidadService.listarTodas());
    }

    //========================
    //Listar activas
    //========================
    @GetMapping("/activas")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<ObtenerEspecialidadDTO>> listarActivas() {

        return ResponseEntity.ok(
                especialidadService.listarActivas());
    }

    //========================
    //Activar
    //========================
    @PutMapping("/activar/{id}")
    public ResponseEntity<ObtenerEspecialidadDTO> activar(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                especialidadService.activarEspecialidad(id));
    }

    //========================
    //Desactivar
    //========================
    @PutMapping("/desactivar/{id}")
    public ResponseEntity<ObtenerEspecialidadDTO> desactivar(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                especialidadService.desactivarEspecialidad(id));
    }
}
