package com.example.beautymanager.Modelo.Entidad;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.example.beautymanager.Modelo.Enums.EstadoCategoriaServicioEnums;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "categoria_servicio", schema = "beautymanager")
public class CategoriaServicioEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_categoria")
    private Long id;

    @Column(name = "nombre", nullable = false, length = 150)
    private String nombre;

    @Column(name = "descripcion", length = 1000)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false)
    private EstadoCategoriaServicioEnums estado;

    @OneToMany(mappedBy = "categoria")
    private List<ServicioEntity> servicios = new ArrayList<>();


    //========================================
    //Especialidades habilitadas para
    //realizar servicios de esta categoría
    //========================================

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "categoria_especialidad", schema = "beautymanager", joinColumns = @JoinColumn(name = "id_categoria"), inverseJoinColumns = @JoinColumn(name = "id_especialidad"))
    private Set<EspecialidadEntity> especialidades = new LinkedHashSet<>();

}
