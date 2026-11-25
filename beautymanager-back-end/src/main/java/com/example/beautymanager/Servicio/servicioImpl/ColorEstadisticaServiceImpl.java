package com.example.beautymanager.Servicio.servicioImpl;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.beautymanager.Modelo.Entidad.ColorEstadisticaEntity;
import com.example.beautymanager.Modelo.Entidad.SecuenciaColorEstadisticaEntity;
import com.example.beautymanager.Repositorio.ColorEstadisticaRepository;
import com.example.beautymanager.Repositorio.SecuenciaColorEstadisticaRepository;
import com.example.beautymanager.Servicio.ColorEstadisticaService;
import com.example.beautymanager.exception.BusinessException;

@Service
public class ColorEstadisticaServiceImpl implements ColorEstadisticaService {

    private static final Long ID_SECUENCIA = 1L;

    private static final long MAXIMO_COLORES = 0xFFFFFFL;

    //========================================
    //Paleta inicial de colores diferentes
    //========================================

    private static final String[] PALETA_INICIAL = {

        "#C65F8A",
        "#5379CF",
        "#3E9C91",
        "#D09A41",
        "#9B68C7",
        "#D36A52",
        "#618B3B",
        "#5DA3B5",
        "#A45EAD",
        "#D38669",
        "#4270A8",
        "#75A85C",
        "#B77D4E",
        "#7657AE",
        "#D35F76",
        "#3C9A73",
        "#C291D9",
        "#5E82D9",
        "#AA9B3C",
        "#B35C6A",
        "#6D9AB8",
        "#A67D56",
        "#6B6BAF",
        "#C76F3D"
    };

    private final ColorEstadisticaRepository colorRepository;

    private final SecuenciaColorEstadisticaRepository secuenciaRepository;

    public ColorEstadisticaServiceImpl(
        ColorEstadisticaRepository colorRepository,
        SecuenciaColorEstadisticaRepository secuenciaRepository
    ) {

        this.colorRepository = colorRepository;
        this.secuenciaRepository = secuenciaRepository;
    }

    //========================================
    //Obtener o asignar colores globales
    //========================================

    @Override
    @Transactional
    public Map<String, String> obtenerOAsignarColores(
        Collection<String> clavesElementos
    ) {

        if (clavesElementos == null) {
            throw new BusinessException(
                "Las claves de los elementos son obligatorias"
            );
        }

        Set<String> clavesUnicas =
            new LinkedHashSet<>(clavesElementos);

        Map<String, String> resultado =
            new LinkedHashMap<>();

        if (clavesUnicas.isEmpty()) {
            return resultado;
        }

        //====================================
        //Validar todas las claves
        //====================================

        for (String clave : clavesUnicas) {

            if (
                clave == null ||
                clave.isBlank() ||
                clave.length() > 120
            ) {
                throw new BusinessException(
                    "La clave del elemento estadístico es inválida"
                );
            }
        }

        //====================================
        //Bloquear secuencia global
        //====================================

        SecuenciaColorEstadisticaEntity secuencia =
            secuenciaRepository
                .bloquearSecuencia(ID_SECUENCIA)
                .orElseThrow(() -> new BusinessException(
                    "No se encontró la secuencia global de colores"
                ));

        //====================================
        //Procesar elementos
        //====================================

        for (String clave : clavesUnicas) {

            ColorEstadisticaEntity existente =
                colorRepository.findByClaveElemento(clave)
                    .orElse(null);

            //================================
            //Conservar color existente
            //================================

            if (existente != null) {

                resultado.put(
                    clave,
                    existente.getColorHex()
                );

                continue;
            }

            //================================
            //Asignar color nuevo
            //================================

            String colorNuevo =
                generarColorDisponible(secuencia);

            ColorEstadisticaEntity entidad =
                new ColorEstadisticaEntity(
                    clave,
                    colorNuevo
                );

            colorRepository.saveAndFlush(entidad);

            resultado.put(
                clave,
                colorNuevo
            );
        }

        return resultado;
    }

    //========================================
    //Generar color exclusivo
    //========================================

    private String generarColorDisponible(
        SecuenciaColorEstadisticaEntity secuencia
    ) {

        while (true) {

            long numero =
                secuencia.tomarSiguienteNumero();

            if (
                numero < 1 ||
                numero > MAXIMO_COLORES
            ) {
                throw new BusinessException(
                    "Se agotó el espacio disponible de colores"
                );
            }

            String color;

            //================================
            //Colores preparados inicialmente
            //================================

            if (numero <= PALETA_INICIAL.length) {

                color = PALETA_INICIAL[
                    (int) numero - 1
                ];

            } else {

                //Permutación determinista
                //sobre los 24 bits RGB.

                long valor = (
                    numero * 0x9E3779L + 0x5E3A21L
                ) & 0xFFFFFFL;

                color = String.format(
                    Locale.ROOT,
                    "#%06X",
                    valor
                );
            }

            //================================
            //Comprobar exclusividad global
            //================================

            if (!colorRepository.existsByColorHex(color)) {
                return color;
            }
        }
    }
}
