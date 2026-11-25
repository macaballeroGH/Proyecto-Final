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
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "reintegro", schema = "beautymanager")
public class ReintegroEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reintegro")
    private Long id;

    // Pago original que se está reintegrando.
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "id_pago",
        nullable = false,
        unique = true
    )
    private PagoEntity pago;

    // Dinero efectivamente devuelto.
    @Column(
        name = "monto",
        nullable = false,
        precision = 15,
        scale = 2
    )
    private BigDecimal monto;

    // Motivo de la devolución.
    @Column(
        name = "motivo",
        nullable = false,
        length = 500
    )
    private String motivo;

    // Fecha en que se realizó el reintegro.
    @Column(
        name = "fecha",
        nullable = false,
        updatable = false
    )
    private LocalDateTime fecha;

    @PrePersist
    public void prePersist() {

        if (fecha == null) {
            fecha = LocalDateTime.now();
        }
    }
}
