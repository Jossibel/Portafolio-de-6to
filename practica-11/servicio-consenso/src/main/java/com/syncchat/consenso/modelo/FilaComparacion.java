package com.syncchat.consenso.modelo;

public record FilaComparacion(
        int nodos,
        int bizantinos,
        boolean cumpleRegla,
        int rondas,
        int rondasConConsenso,
        double porcentajeConsenso,
        int rondasConInconsistencias) {
}
