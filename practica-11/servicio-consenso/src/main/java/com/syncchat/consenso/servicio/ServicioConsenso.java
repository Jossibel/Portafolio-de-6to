package com.syncchat.consenso.servicio;

import com.syncchat.consenso.modelo.FilaComparacion;
import com.syncchat.consenso.modelo.Nodo;
import com.syncchat.consenso.modelo.ResultadoEleccion;
import com.syncchat.consenso.modelo.ResultadoRonda;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class ServicioConsenso {

    private List<Nodo> nodos = new ArrayList<>();
    private ResultadoEleccion ultimaEleccion;
    private int rondasEjecutadas = 0;

    public ServicioConsenso() {
        configurar(4, List.of());
    }

    public synchronized Map<String, Object> configurar(int cantidad, List<Integer> bizantinos) {
        if (cantidad < 4) throw new IllegalArgumentException("El escenario necesita minimo 4 nodos");
        nodos = new ArrayList<>();
        for (int i = 1; i <= cantidad; i++) {
            Nodo n = new Nodo(i);
            n.setBizantino(bizantinos.contains(i));
            nodos.add(n);
        }
        ultimaEleccion = null;
        rondasEjecutadas = 0;
        return estado();
    }

    public synchronized Map<String, Object> cambiarEstado(int id, boolean activo) {
        nodos.get(id - 1).setActivo(activo);
        if (!activo) nodos.get(id - 1).setCoordinador(false);
        return estado();
    }

    public synchronized ResultadoEleccion elegirCoordinador(int iniciador) {
        if (iniciador < 1 || iniciador > nodos.size()) {
            throw new IllegalArgumentException("No existe el nodo N" + iniciador);
        }
        ultimaEleccion = new EleccionBully(nodos).ejecutar(iniciador);
        return ultimaEleccion;
    }

    public synchronized List<ResultadoRonda> ejecutarRondas(int cantidad, long semilla) {
        ConsensoBft consenso = new ConsensoBft(nodos, semilla);
        List<ResultadoRonda> rondas = new ArrayList<>();
        for (int i = 1; i <= cantidad; i++) {
            rondasEjecutadas++;
            rondas.add(consenso.ejecutarRonda(rondasEjecutadas));
        }
        return rondas;
    }

    // Compara 4 y 7 nodos con 0, 1 y 2 nodos bizantinos
    public List<FilaComparacion> comparar(int rondas, long semilla) {
        List<FilaComparacion> filas = new ArrayList<>();
        for (int n : new int[]{4, 7}) {
            for (int f = 0; f <= 2; f++) {
                List<Nodo> prueba = new ArrayList<>();
                for (int i = 1; i <= n; i++) {
                    Nodo nodo = new Nodo(i);
                    nodo.setBizantino(i >= 2 && i < 2 + f); // bizantinos: N2 y N3
                    prueba.add(nodo);
                }
                new EleccionBully(prueba).ejecutar(1);
                ConsensoBft consenso = new ConsensoBft(prueba, semilla);
                int conConsenso = 0;
                int conInconsistencias = 0;
                for (int r = 1; r <= rondas; r++) {
                    ResultadoRonda resultado = consenso.ejecutarRonda(r);
                    if (resultado.consensoHonesto()) conConsenso++;
                    if (!resultado.inconsistencias().isEmpty()) conInconsistencias++;
                }
                double porcentaje = Math.round(conConsenso * 1000.0 / rondas) / 10.0;
                filas.add(new FilaComparacion(n, f, n >= 3 * f + 1, rondas, conConsenso, porcentaje, conInconsistencias));
            }
        }
        return filas;
    }

    public synchronized Map<String, Object> estado() {
        List<Map<String, Object>> lista = new ArrayList<>();
        String coordinador = null;
        int bizantinos = 0;
        for (Nodo n : nodos) {
            Map<String, Object> fila = new LinkedHashMap<>();
            fila.put("id", n.getId());
            fila.put("nombre", n.getNombre());
            fila.put("activo", n.isActivo());
            fila.put("bizantino", n.isBizantino());
            fila.put("coordinador", n.isCoordinador());
            lista.add(fila);
            if (n.isCoordinador()) coordinador = n.getNombre();
            if (n.isBizantino()) bizantinos++;
        }
        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("nodos", lista);
        respuesta.put("coordinador", coordinador);
        respuesta.put("totalNodos", nodos.size());
        respuesta.put("bizantinos", bizantinos);
        respuesta.put("cumpleRegla", nodos.size() >= 3 * bizantinos + 1);
        respuesta.put("ultimaEleccion", ultimaEleccion);
        return respuesta;
    }
}
