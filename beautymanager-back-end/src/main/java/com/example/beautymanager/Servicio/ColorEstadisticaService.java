package com.example.beautymanager.Servicio;

import java.util.Collection;
import java.util.Map;

public interface ColorEstadisticaService {

    Map<String, String> obtenerOAsignarColores(
        Collection<String> clavesElementos
    );
}
