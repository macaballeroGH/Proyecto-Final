package com.example.beautymanager.Modelo.Entidad;

import com.example.beautymanager.Modelo.Enums.EstadoEspecialidadEnums;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "especialidad", schema = "beautymanager")
public class EspecialidadEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_especialidad")
    private Long id;

    @Column(name = "nombre", nullable = false, length = 150, unique = true)
    private String nombre;

    @Column(name = "descripcion", length = 1000)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private EstadoEspecialidadEnums estado;

    @Column(name = "codigo_legado", length = 60, unique = true)
    private String codigoLegado;

    @PrePersist
    public void prePersist() {
        if (estado == null) {
            estado = EstadoEspecialidadEnums.ACTIVO;
        }
    }
}
