package com.syncchat.consenso.modelo;

import java.util.List;
import java.util.Map;

// Lo que se registra en cada ronda: votos recibidos, decision final e inconsistencias
public record ResultadoRonda(
        int ronda,
        String decision,
        Map<String, List<String>> votosRecibidos,
        Map<String, String> decisionesNodos,
        String decisionFinal,
        boolean consensoHonesto,
        List<String> inconsistencias) {
}
