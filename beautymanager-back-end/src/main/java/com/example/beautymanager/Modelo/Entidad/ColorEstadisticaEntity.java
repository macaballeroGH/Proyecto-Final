package com.example.beautymanager.Modelo.Entidad;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;

@Entity
@Getter
@Table(
    name = "color_estadistica",
    schema = "beautymanager",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_color_estadistica_elemento",
            columnNames = {"clave_elemento"}
        ),
        @UniqueConstraint(
            name = "uk_color_estadistica_hex",
            columnNames = {"color_hex"}
        )
    }
)
public class ColorEstadisticaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_color_estadistica")
    private Long id;

    @Column(
        name = "clave_elemento",
        nullable = false,
        updatable = false,
        length = 120
    )
    private String claveElemento;

    @Column(
        name = "color_hex",
        nullable = false,
        updatable = false,
        length = 7
    )
    private String colorHex;

    @Column(
        name = "fecha_asignacion",
        nullable = false,
        updatable = false
    )
    private LocalDateTime fechaAsignacion;

    protected ColorEstadisticaEntity() {
    }

    public ColorEstadisticaEntity(
        String claveElemento,
        String colorHex
    ) {

        this.claveElemento = claveElemento;
        this.colorHex = colorHex;
        this.fechaAsignacion = LocalDateTime.now();
    }
}
