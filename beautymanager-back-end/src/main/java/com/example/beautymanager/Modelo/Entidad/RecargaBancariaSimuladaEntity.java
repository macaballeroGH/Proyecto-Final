package com.example.beautymanager.Modelo.Entidad;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(
    name = "recarga_bancaria_simulada",
    schema = "beautymanager"
)
public class RecargaBancariaSimuladaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_recarga")
    private Long id;

    @Column(
        name = "codigo_operacion",
        nullable = false,
        unique = true,
        length = 36
    )
    private String codigoOperacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "id_cuenta_bancaria",
        nullable = false
    )
    private CuentaBancariaSimuladaEntity cuentaBancaria;

    @Column(
        name = "monto",
        nullable = false,
        precision = 19,
        scale = 2
    )
    private BigDecimal monto;

    @Column(
        name = "fecha_creacion",
        nullable = false,
        updatable = false
    )
    private LocalDateTime fechaCreacion = LocalDateTime.now();
}
