package com.example.beautymanager.Controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.beautymanager.Modelo.DTO.ObtenerBilleteraDTO;
import com.example.beautymanager.Modelo.DTO.ObtenerCuentaBancariaSimuladaDTO;
import com.example.beautymanager.Modelo.DTO.RecargarDesdeBancoDTO;
import com.example.beautymanager.Servicio.CuentaBancariaSimuladaService;
import com.example.beautymanager.Servicio.RecargaBancariaSimuladaService;

@RestController
@RequestMapping("/banco-simulado")
@PreAuthorize("hasAnyRole('CLIENTE', 'EMPLEADO', 'ADMIN')")
public class BancoSimuladoController {

    private final RecargaBancariaSimuladaService recargaService;
    private final CuentaBancariaSimuladaService cuentaService;

    public BancoSimuladoController(
        RecargaBancariaSimuladaService recargaService, CuentaBancariaSimuladaService cuentaService
    ) {
        this.recargaService = recargaService;
        this.cuentaService = cuentaService;
    }

    //========================================
    //Recargar billetera desde banco simulado
    //========================================

    @PostMapping("/recargar")
    public ResponseEntity<ObtenerBilleteraDTO> recargar(
        @RequestBody RecargarDesdeBancoDTO datos,
        Authentication autenticacion
    ) {

        Long idUsuario =
            (Long) autenticacion.getPrincipal();

        return ResponseEntity.ok(
            recargaService.recargar(idUsuario, datos)
        );
    }


//========================================
//Consultar mi cuenta bancaria simulada
//========================================
@GetMapping("/mi-cuenta")
public ResponseEntity<ObtenerCuentaBancariaSimuladaDTO> obtenerMiCuenta(
    Authentication autenticacion
) {

    Long idUsuario =
        (Long) autenticacion.getPrincipal();

    return ResponseEntity.ok(
        cuentaService.obtenerPorUsuario(idUsuario)
    );
}

}
