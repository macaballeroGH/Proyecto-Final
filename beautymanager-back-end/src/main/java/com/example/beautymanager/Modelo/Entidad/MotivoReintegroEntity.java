package com.example.beautymanager.Modelo.Entidad;

import com.example.beautymanager.Modelo.Enums.CausaReintegroEnums;
import com.example.beautymanager.Modelo.Enums.EstadoMotivoReintegroEnums;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(
    name = "motivo_reintegro",
    schema = "beautymanager",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_motivo_reintegro_nombre",
            columnNames = "nombre"
        )
    }
)
public class MotivoReintegroEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_motivo_reintegro")
    private Long id;

    @Column(
        name = "nombre",
        nullable = false,
        length = 150
    )
    private String nombre;

    @Column(
        name = "descripcion",
        length = 1000
    )
    private String descripcion;

    // Situación que determina la política económica.
    @Enumerated(EnumType.STRING)
    @Column(
        name = "causa_base",
        nullable = false,
        length = 40
    )
    private CausaReintegroEnums causaBase;

    @Enumerated(EnumType.STRING)
    @Column(
        name = "estado",
        nullable = false,
        length = 10
    )
    private EstadoMotivoReintegroEnums estado;

    @PrePersist
    public void prePersist() {

        if (estado == null) {
            estado = EstadoMotivoReintegroEnums.ACTIVO;
        }
    }
}
