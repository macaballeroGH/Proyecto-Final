package com.example.beautymanager.Configuracion;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.example.beautymanager.Modelo.Entidad.SecuenciaColorEstadisticaEntity;
import com.example.beautymanager.Repositorio.SecuenciaColorEstadisticaRepository;

@Component
public class InicializadorColoresEstadisticas implements ApplicationRunner {

    private final SecuenciaColorEstadisticaRepository secuenciaRepository;

    public InicializadorColoresEstadisticas(
        SecuenciaColorEstadisticaRepository secuenciaRepository
    ) {
        this.secuenciaRepository = secuenciaRepository;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {

        if (!secuenciaRepository.existsById(1L)) {

            SecuenciaColorEstadisticaEntity secuencia =
                new SecuenciaColorEstadisticaEntity(1L);

            secuenciaRepository.saveAndFlush(secuencia);
        }
    }
}
