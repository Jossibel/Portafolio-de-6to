package com.syncchat.consenso.servicio;

import com.syncchat.consenso.modelo.Nodo;
import com.syncchat.consenso.modelo.ResultadoRonda;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

// Votacion simple para la decision "Aprobar Transaccion"
public class ConsensoBft {

    public static final String DECISION = "Aprobar Transaccion";
    public static final String SI = "SI";
    public static final String NO = "NO";
    public static final String SIN_MAYORIA = "SIN MAYORIA";

    private final List<Nodo> nodos;
    private final Random random;

    public ConsensoBft(List<Nodo> nodos, long semilla) {
        this.nodos = nodos;
        this.random = new Random(semilla);
    }

    public ResultadoRonda ejecutarRonda(int numero) {
        List<Nodo> activos = nodos.stream().filter(Nodo::isActivo).toList();
        Nodo coordinador = activos.stream().filter(Nodo::isCoordinador).findFirst()
                .orElseThrow(() -> new IllegalStateException("Primero hay que elegir un coordinador"));

        // 1. Cada nodo envia su voto a todos los nodos (votos[emisor][receptor])
        Map<Integer, Map<Integer, String>> votos = new LinkedHashMap<>();
        for (Nodo emisor : activos) {
            votos.put(emisor.getId(), emitirVotos(emisor, activos));
        }

        // 2. Cada nodo decide con la mayoria de los votos que le llegaron
        Map<String, List<String>> votosRecibidos = new LinkedHashMap<>();
        Map<String, String> decisiones = new LinkedHashMap<>();
        for (Nodo receptor : activos) {
            List<String> recibidos = new ArrayList<>();
            int si = 0;
            int no = 0;
            for (Nodo emisor : activos) {
                String voto = votos.get(emisor.getId()).get(receptor.getId());
                recibidos.add(emisor.getNombre() + "=" + voto);
                if (voto.equals(SI)) si++; else no++;
            }
            votosRecibidos.put(receptor.getNombre(), recibidos);
            decisiones.put(receptor.getNombre(), mayoria(si, no, activos.size()));
        }

        // 3. El coordinador recopila la decision de cada nodo
        //    (los bizantinos tambien le mandan una decision al azar)
        int si = 0;
        int no = 0;
        for (Nodo n : activos) {
            String reportada = n.isBizantino() ? azar() : decisiones.get(n.getNombre());
            if (reportada.equals(SI)) si++;
            else if (reportada.equals(NO)) no++;
        }
        String decisionFinal = mayoria(si, no, activos.size());

        // 4. Inconsistencias: nodos que mandaron votos distintos a nodos distintos
        //    y nodos honestos que no llegaron a la misma decision
        List<String> inconsistencias = new ArrayList<>();
        for (Nodo emisor : activos) {
            Set<String> distintos = new LinkedHashSet<>(votos.get(emisor.getId()).values());
            if (distintos.size() > 1) {
                inconsistencias.add(emisor.getNombre() + " envio votos contradictorios " + votos.get(emisor.getId()).toString()
                        .replace("=", "<-").replaceAll("(\\d+)<-", "N$1:"));
            }
        }
        Set<String> decisionesHonestas = new LinkedHashSet<>();
        for (Nodo n : activos) {
            if (!n.isBizantino()) decisionesHonestas.add(decisiones.get(n.getNombre()));
        }
        boolean consenso = decisionesHonestas.size() == 1 && decisionFinal.equals(decisionesHonestas.iterator().next())
                && !decisionFinal.equals(SIN_MAYORIA);
        if (decisionesHonestas.size() > 1) {
            inconsistencias.add("Los nodos honestos no decidieron lo mismo: " + decisionesHonestas);
        }
        if (!consenso && decisionesHonestas.size() == 1) {
            inconsistencias.add("El coordinador " + coordinador.getNombre() + " no obtuvo mayoria (" + decisionFinal + ")");
        }

        return new ResultadoRonda(numero, DECISION, votosRecibidos, decisiones, decisionFinal, consenso, inconsistencias);
    }

    // Un nodo honesto vota SI a todos. Un bizantino manda SI a unos y NO a otros
    private Map<Integer, String> emitirVotos(Nodo emisor, List<Nodo> activos) {
        Map<Integer, String> enviados = new LinkedHashMap<>();
        if (!emisor.isBizantino()) {
            for (Nodo r : activos) enviados.put(r.getId(), SI);
            return enviados;
        }
        do {
            enviados.clear();
            for (Nodo r : activos) enviados.put(r.getId(), azar());
        } while (!(enviados.containsValue(SI) && enviados.containsValue(NO)));
        return enviados;
    }

    private String mayoria(int si, int no, int total) {
        if (si > total / 2) return SI;
        if (no > total / 2) return NO;
        return SIN_MAYORIA;
    }

    private String azar() {
        return random.nextBoolean() ? SI : NO;
    }
}
