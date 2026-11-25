package com.example.beautymanager.Modelo.Enums;

public enum OrigenCobroEnums {

    // La clienta transfirió dinero a ADMIN.
    TRANSFERENCIA_ADMIN,

    // Se descontó dinero de la billetera
    // sin acreditar otra billetera.
    DEBITO_DIRECTO,

    // El pago se registró por otro medio.
    OTRO_MEDIO
}
