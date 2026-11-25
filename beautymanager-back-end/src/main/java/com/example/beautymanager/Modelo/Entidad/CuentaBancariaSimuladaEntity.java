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
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(
    name = "cuenta_bancaria_simulada",
    schema = "beautymanager"
)
public class CuentaBancariaSimuladaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cuenta_bancaria")
    private Long id;

    //========================================
    //Saldo ficticio disponible
    //========================================

    @Column(
        name = "saldo",
        nullable = false,
        precision = 19,
        scale = 2
    )
    private BigDecimal saldo = BigDecimal.ZERO;

    //========================================
    //Fecha de creación
    //========================================

    @Column(
        name = "fecha_creacion",
        nullable = false,
        updatable = false
    )
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    //========================================
    //Usuario propietario
    //========================================

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "id_usuario",
        nullable = false,
        unique = true
    )
    private UsuarioEntity usuario;
}
