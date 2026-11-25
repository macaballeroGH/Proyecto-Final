package com.example.beautymanager.Controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.beautymanager.Modelo.DTO.GuardarEstadisticaPersonalizadaDTO;
import com.example.beautymanager.Modelo.DTO.ObtenerEstadisticaPersonalizadaDTO;
import com.example.beautymanager.Modelo.DTO.ResultadoEstadisticaPersonalizadaDTO;
import com.example.beautymanager.Modelo.Enums.DimensionEstadisticaEnums;
import com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums;
import com.example.beautymanager.Servicio.EstadisticaPersonalizadaService;
import com.example.beautymanager.Servicio.MotorEstadisticasService;

@RestController
@RequestMapping("/estadisticas/personalizadas")
@PreAuthorize("hasRole('ADMIN')")
public class EstadisticaPersonalizadaController {

    private final EstadisticaPersonalizadaService estadisticaService;
    private final MotorEstadisticasService motorEstadisticasService;

    public EstadisticaPersonalizadaController(
        EstadisticaPersonalizadaService estadisticaService, MotorEstadisticasService motorEstadisticasService
    ) {
        this.estadisticaService = estadisticaService;
        this.motorEstadisticasService = motorEstadisticasService;
    }

    //========================================
    //Consultar catálogo
    //========================================
    @GetMapping("/catalogo")
    public ResponseEntity<
        Map<MetricaEstadisticaEnums, List<DimensionEstadisticaEnums>>
    > catalogo() {

        return ResponseEntity.ok(
            estadisticaService.obtenerCatalogo()
        );
    }

    //========================================
    //Crear estadística
    //========================================
    @PostMapping
    public ResponseEntity<ObtenerEstadisticaPersonalizadaDTO> crear(
        @RequestBody GuardarEstadisticaPersonalizadaDTO datos
    ) {

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(estadisticaService.crear(datos));
    }

    //========================================
    //Listar estadísticas
    //========================================
    @GetMapping
    public ResponseEntity<List<ObtenerEstadisticaPersonalizadaDTO>> listar() {

        return ResponseEntity.ok(
            estadisticaService.listar()
        );
    }

    //========================================
    //Actualizar estadística
    //========================================
    @PutMapping("/{id}")
    public ResponseEntity<ObtenerEstadisticaPersonalizadaDTO> actualizar(
        @PathVariable Long id,
        @RequestBody GuardarEstadisticaPersonalizadaDTO datos
    ) {

        return ResponseEntity.ok(
            estadisticaService.actualizar(id, datos)
        );
    }

    //========================================
    //Desactivar estadística
    //========================================
    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<ObtenerEstadisticaPersonalizadaDTO> desactivar(
        @PathVariable Long id
    ) {

        return ResponseEntity.ok(
            estadisticaService.cambiarEstado(id, false)
        );
    }

    //========================================
    //Reactivar estadística
    //========================================
    @PatchMapping("/{id}/activar")
    public ResponseEntity<ObtenerEstadisticaPersonalizadaDTO> activar(
        @PathVariable Long id
    ) {

        return ResponseEntity.ok(
            estadisticaService.cambiarEstado(id, true)
        );
    }


//========================================
//Ejecutar estadística personalizada
//========================================

@GetMapping("/{id}/ejecutar")
public ResponseEntity<ResultadoEstadisticaPersonalizadaDTO> ejecutar(
    @PathVariable Long id,

    @RequestParam
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate fechaInicio,

    @RequestParam
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    LocalDate fechaFin
) {

    return ResponseEntity.ok(
        motorEstadisticasService.ejecutar(
            id,
            fechaInicio,
            fechaFin
        )
    );
}

}
