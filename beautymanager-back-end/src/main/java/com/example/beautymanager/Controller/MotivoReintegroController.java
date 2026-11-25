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

import com.example.beautymanager.Modelo.DTO.ActualizarMotivoReintegroDTO;
import com.example.beautymanager.Modelo.DTO.CrearMotivoReintegroDTO;
import com.example.beautymanager.Modelo.DTO.ObtenerMotivoReintegroDTO;
import com.example.beautymanager.Servicio.MotivoReintegroService;

@RestController
@RequestMapping("/motivo-reintegro")
public class MotivoReintegroController {

    private final MotivoReintegroService motivoReintegroService;

    public MotivoReintegroController(
            MotivoReintegroService motivoReintegroService) {

        this.motivoReintegroService = motivoReintegroService;
    }

    //========================================
    //Crear motivo de reintegro
    //========================================
    @PostMapping("/crear")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ObtenerMotivoReintegroDTO> crearMotivo(
            @RequestBody CrearMotivoReintegroDTO datos) {

        ObtenerMotivoReintegroDTO resultado =
            motivoReintegroService.crearMotivo(datos);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(resultado);
    }

    //========================================
    //Actualizar motivo de reintegro
    //========================================
    @PutMapping("/actualizar/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ObtenerMotivoReintegroDTO> actualizarMotivo(
            @PathVariable Long id,
            @RequestBody ActualizarMotivoReintegroDTO datos) {

        return ResponseEntity.ok(
            motivoReintegroService.actualizarMotivo(id, datos)
        );
    }

    //========================================
    //Obtener motivo por ID
    //========================================
    @GetMapping("/id/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ObtenerMotivoReintegroDTO> obtenerPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(
            motivoReintegroService.obtenerPorId(id)
        );
    }

    //========================================
    //Listar todos los motivos
    //========================================
    @GetMapping("/listar-todos")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ObtenerMotivoReintegroDTO>> listarTodos() {

        return ResponseEntity.ok(
            motivoReintegroService.listarTodos()
        );
    }

    //========================================
    //Listar motivos activos
    //========================================
    @GetMapping("/listar-activos")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ObtenerMotivoReintegroDTO>> listarActivos() {

        return ResponseEntity.ok(
            motivoReintegroService.listarActivos()
        );
    }
}
