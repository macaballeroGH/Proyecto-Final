package com.example.beautymanager.Controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.beautymanager.Modelo.DTO.CrearCierreLocalDTO;
import com.example.beautymanager.Modelo.DTO.ObtenerCierreLocalDTO;
import com.example.beautymanager.Modelo.DTO.ObtenerImpactoCierreDTO;
import com.example.beautymanager.Servicio.CierreLocalService;

@RestController
@RequestMapping("/cierre-local")
@PreAuthorize("hasRole('ADMIN')")
public class CierreLocalController {

    private final CierreLocalService cierreLocalService;

    public CierreLocalController(
            CierreLocalService cierreLocalService) {

        this.cierreLocalService = cierreLocalService;
    }

    //========================================
    //Crear cierre del local
    //========================================

    @PostMapping("/crear")
    public ResponseEntity<ObtenerCierreLocalDTO> crearCierre(
            @RequestBody CrearCierreLocalDTO datos) {

        ObtenerCierreLocalDTO resultado =
            cierreLocalService.crearCierre(datos);

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(resultado);
    }

    //========================================
    //Cancelar cierre programado
    //========================================

    @PutMapping("/cancelar/{id}")
    public ResponseEntity<ObtenerCierreLocalDTO> cancelarCierre(
            @PathVariable Long id) {

        ObtenerCierreLocalDTO resultado =
            cierreLocalService.cancelarCierre(id);

        return ResponseEntity.ok(resultado);
    }

    //========================================
    //Listar todos los cierres
    //========================================

    @GetMapping("/listar-todos")
    public ResponseEntity<List<ObtenerCierreLocalDTO>> listarTodos() {

        return ResponseEntity.ok(
            cierreLocalService.listarTodos()
        );
    }

    //========================================
    //Listar cierres activos en un período
    //========================================

    @GetMapping("/listar-activos")
    public ResponseEntity<List<ObtenerCierreLocalDTO>> listarActivos(
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime inicio,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime fin) {

        return ResponseEntity.ok(
            cierreLocalService.listarActivosEnRango(
                inicio,
                fin
            )
        );
    }

    @GetMapping("/previsualizar")
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<ObtenerImpactoCierreDTO> previsualizarCierre(

        @RequestParam
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        LocalDateTime inicio,

        @RequestParam
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
        LocalDateTime fin) {

    ObtenerImpactoCierreDTO impacto =
        cierreLocalService.previsualizarCierre(
            inicio,
            fin
        );

    return ResponseEntity.ok(impacto);
}
}
