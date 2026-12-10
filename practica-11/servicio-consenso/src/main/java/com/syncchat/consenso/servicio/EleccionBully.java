package com.syncchat.consenso.servicio;

import com.syncchat.consenso.modelo.Nodo;
import com.syncchat.consenso.modelo.ResultadoEleccion;
import java.util.ArrayList;
import java.util.List;

// Algoritmo Bully de la practica 10 adaptado a la lista de nodos
public class EleccionBully {

    private final List<Nodo> nodos;
    private final List<String> mensajes = new ArrayList<>();
    private final List<Integer> yaIniciaron = new ArrayList<>();
    private Nodo ganador;

    public EleccionBully(List<Nodo> nodos) {
        this.nodos = nodos;
    }

    public ResultadoEleccion ejecutar(int iniciador) {
        for (Nodo n : nodos) {
            n.setCoordinador(false);
        }
        Nodo inicio = nodos.get(iniciador - 1);
        if (!inicio.isActivo()) {
            throw new IllegalArgumentException("El nodo " + inicio.getNombre() + " esta inactivo y no puede iniciar la eleccion");
        }
        mensajes.add(inicio.getNombre() + " detecta que no hay coordinador e inicia la eleccion");
        eleccion(inicio);
        return new ResultadoEleccion(inicio.getNombre(), ganador.getNombre(), contarMensajes(), mensajes);
    }

    private void eleccion(Nodo p) {
        if (yaIniciaron.contains(p.getId())) {
            return;
        }
        yaIniciaron.add(p.getId());

        List<Nodo> respondieron = new ArrayList<>();
        for (Nodo otro : nodos) {
            if (otro.getId() > p.getId()) {
                if (otro.isActivo()) {
                    mensajes.add(p.getNombre() + " -> " + otro.getNombre() + " : ELECTION");
                    mensajes.add(otro.getNombre() + " -> " + p.getNombre() + " : OK");
                    respondieron.add(otro);
                } else {
                    mensajes.add(p.getNombre() + " -> " + otro.getNombre() + " : ELECTION (sin respuesta, inactivo)");
                }
            }
        }

        if (respondieron.isEmpty()) {
            ganador = p;
            p.setCoordinador(true);
            for (Nodo otro : nodos) {
                if (otro.getId() < p.getId() && otro.isActivo()) {
                    mensajes.add(p.getNombre() + " -> " + otro.getNombre() + " : COORDINATOR");
                }
            }
        } else {
            for (Nodo otro : respondieron) {
                eleccion(otro);
            }
        }
    }

    private int contarMensajes() {
        int total = 0;
        for (String m : mensajes) {
            if (m.contains(" : ")) total++;
        }
        return total;
    }
}
