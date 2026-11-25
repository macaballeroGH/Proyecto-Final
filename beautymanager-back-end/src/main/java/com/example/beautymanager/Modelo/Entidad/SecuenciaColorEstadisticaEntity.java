package com.example.beautymanager.Modelo.Entidad;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

@Entity
@Getter
@Table(
    name = "secuencia_color_estadistica",
    schema = "beautymanager"
)
public class SecuenciaColorEstadisticaEntity {

    @Id
    @Column(name = "id_secuencia")
    private Long id;

    @Column(
        name = "siguiente_numero",
        nullable = false
    )
    private Long siguienteNumero;

    protected SecuenciaColorEstadisticaEntity() {
    }

    public SecuenciaColorEstadisticaEntity(Long id) {

        this.id = id;
        this.siguienteNumero = 1L;
    }

    public long tomarSiguienteNumero() {

        long numero = siguienteNumero;

        siguienteNumero++;

        return numero;
    }
}
