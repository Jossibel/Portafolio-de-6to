package com.syncchat.consenso;

import static org.junit.jupiter.api.Assertions.*;

import com.syncchat.consenso.modelo.FilaComparacion;
import com.syncchat.consenso.modelo.Nodo;
import com.syncchat.consenso.servicio.ConsensoBft;
import com.syncchat.consenso.servicio.EleccionBully;
import com.syncchat.consenso.servicio.ServicioConsenso;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ConsensoBftTest {

    private List<Nodo> crear(int n, int... bizantinos) {
        List<Nodo> nodos = new ArrayList<>();
        for (int i = 1; i <= n; i++) nodos.add(new Nodo(i));
        for (int b : bizantinos) nodos.get(b - 1).setBizantino(true);
        return nodos;
    }

    @Test
    void bullyEligeAlNodoActivoConMayorId() {
        List<Nodo> nodos = crear(5);
        nodos.get(4).setActivo(false);
        assertEquals("N4", new EleccionBully(nodos).ejecutar(2).coordinador());
    }

    @Test
    void unNodoInactivoNoPuedeIniciarLaEleccion() {
        List<Nodo> nodos = crear(4);
        nodos.get(0).setActivo(false);
        assertThrows(IllegalArgumentException.class, () -> new EleccionBully(nodos).ejecutar(1));
    }

    @Test
    void sinBizantinosSiempreHayConsenso() {
        List<Nodo> nodos = crear(4);
        new EleccionBully(nodos).ejecutar(1);
        ConsensoBft c = new ConsensoBft(nodos, 1);
        for (int r = 1; r <= 20; r++) {
            assertTrue(c.ejecutarRonda(r).consensoHonesto());
            assertEquals("SI", c.ejecutarRonda(r).decisionFinal());
        }
    }

    @Test
    void sieteNodosToleranDosBizantinos() {
        List<Nodo> nodos = crear(7, 2, 3);
        new EleccionBully(nodos).ejecutar(1);
        ConsensoBft c = new ConsensoBft(nodos, 5);
        for (int r = 1; r <= 50; r++) {
            assertTrue(c.ejecutarRonda(r).consensoHonesto());
        }
    }

    @Test
    void cuatroNodosNoToleranDosBizantinos() {
        List<FilaComparacion> filas = new ServicioConsenso().comparar(50, 11);
        FilaComparacion n4f2 = filas.stream().filter(f -> f.nodos() == 4 && f.bizantinos() == 2).findFirst().orElseThrow();
        assertFalse(n4f2.cumpleRegla());
        assertTrue(n4f2.rondasConConsenso() < 50);
    }
}
