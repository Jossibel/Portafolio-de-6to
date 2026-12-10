package com.syncchat.consenso.modelo;

import java.util.List;

public record ResultadoEleccion(String iniciador, String coordinador, int totalMensajes, List<String> mensajes) {
}
