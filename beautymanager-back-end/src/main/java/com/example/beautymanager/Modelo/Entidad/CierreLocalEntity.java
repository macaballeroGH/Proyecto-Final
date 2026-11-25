package com.example.beautymanager.Modelo.Entidad;

import java.time.LocalDateTime;

import com.example.beautymanager.Modelo.Enums.EstadoCierreLocalEnums;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "cierre_local", schema = "beautymanager")
public class CierreLocalEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cierre_local")
    private Long id;

    //========================================
    //Período del cierre
    //========================================

    @Column(name = "inicio", nullable = false)
    private LocalDateTime inicio;

    @Column(name = "fin", nullable = false)
    private LocalDateTime fin;

    //========================================
    //Motivo
    //========================================

    @Column(name = "motivo", nullable = false, length = 500)
    private String motivo;

    //========================================
    //Estado
    //========================================

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoCierreLocalEnums estado;

    //========================================
    //Auditoría
    //========================================

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @PrePersist
    public void prePersist() {

        if (estado == null) {
            estado = EstadoCierreLocalEnums.ACTIVO;
        }

        if (fechaCreacion == null) {
            fechaCreacion = LocalDateTime.now();
        }
    }
}
