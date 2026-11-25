package com.example.beautymanager.Modelo.Entidad;

import java.time.LocalDateTime;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.example.beautymanager.Modelo.Enums.DimensionEstadisticaEnums;
import com.example.beautymanager.Modelo.Enums.MetricaEstadisticaEnums;
import com.example.beautymanager.Modelo.Enums.TipoGraficoEstadisticaEnums;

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
@Table(
    name = "estadistica_personalizada",
    schema = "beautymanager"
)
public class EstadisticaPersonalizadaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_estadistica_personalizada")
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    
@Enumerated(EnumType.STRING)
@JdbcTypeCode(SqlTypes.VARCHAR)
@Column(name = "metrica", nullable = false, length = 100)
private MetricaEstadisticaEnums metrica;

@Enumerated(EnumType.STRING)
@JdbcTypeCode(SqlTypes.VARCHAR)
@Column(name = "dimension", nullable = false, length = 100)
private DimensionEstadisticaEnums dimension;


    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_grafico", nullable = false)
    private TipoGraficoEstadisticaEnums tipoGrafico;

    @Column(name = "id_categoria_servicio")
    private Long idCategoriaServicio;

    @Column(name = "id_servicio")
    private Long idServicio;

    @Column(name = "id_empleado")
    private Long idEmpleado;

    @Column(nullable = false)
    private Boolean activo = true;

    @Column(name = "fecha_creacion", nullable = false)
    private LocalDateTime fechaCreacion;

    @PrePersist
    public void prePersist() {

        if (fechaCreacion == null) {
            fechaCreacion = LocalDateTime.now();
        }

        if (activo == null) {
            activo = true;
        }
    }
}
