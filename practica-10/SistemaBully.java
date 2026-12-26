import java.util.ArrayList;
import java.util.List;

public class SistemaBully {

    private List<Proceso> procesos = new ArrayList<>();
    private List<Integer> yaIniciaron = new ArrayList<>();
    private Registro registro;
    private int coordinador;

    // Crea los procesos P1 ... Pn y deja a Pn como coordinador
    public SistemaBully(int n) {
        for (int i = 1; i <= n; i++) {
            procesos.add(new Proceso(i));
        }
        coordinador = n;
        getProceso(n).setCoordinador(true);
    }

    public Proceso getProceso(int id) {
        return procesos.get(id - 1);
    }

    public int getCoordinador() {
        return coordinador;
    }

    public void mostrarProcesos() {
        for (Proceso p : procesos) {
            String linea = "  P" + p.getId() + " | " + p.getEstado();
            if (p.isCoordinador()) {
                linea += "  <- coordinador";
            }
            System.out.println(linea);
        }
    }

    // Se apaga un proceso (simula la falla)
    public void desactivar(int id) {
        getProceso(id).setActivo(false);
    }

    // El proceso "detector" intenta comunicarse con el coordinador
    public boolean detectarFalla(int detector) {
        Proceso coord = getProceso(coordinador);
        return !coord.isActivo();
    }

    public Registro iniciarEleccion(int iniciador, boolean imprimir) {
        registro = new Registro(imprimir);
        yaIniciaron.clear();
        eleccion(getProceso(iniciador));
        return registro;
    }

    private void eleccion(Proceso p) {
        if (yaIniciaron.contains(p.getId())) {
            return; // este proceso ya hizo su eleccion
        }
        yaIniciaron.add(p.getId());
        registro.nota("P" + p.getId() + " inicia una eleccion");

        // 1. ELECTION a todos los procesos con ID mayor
        List<Proceso> respondieron = new ArrayList<>();
        for (Proceso otro : procesos) {
            if (otro.getId() > p.getId()) {
                boolean recibido = p.enviarMensaje(otro, "ELECTION", registro);
                if (recibido) {
                    // 2. el proceso activo responde OK
                    otro.enviarMensaje(p, "OK", registro);
                    respondieron.add(otro);
                }
            }
        }

        if (respondieron.isEmpty()) {
            // Nadie con ID mayor respondio: espera el timeout y gana
            try {
                Thread.sleep(Registro.TIMEOUT_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            registro.nota("Nadie respondio a P" + p.getId() + " (timeout), P" + p.getId() + " gana la eleccion");
            anunciarCoordinador(p);
        } else {
            // 3. los que respondieron OK siguen con su propia eleccion
            for (Proceso otro : respondieron) {
                eleccion(otro);
            }
        }
    }

    // 4. El ganador avisa a todos los procesos activos con COORDINATOR
    private void anunciarCoordinador(Proceso ganador) {
        getProceso(coordinador).setCoordinador(false);
        coordinador = ganador.getId();
        ganador.setCoordinador(true);
        for (Proceso otro : procesos) {
            if (otro.getId() < ganador.getId() && otro.isActivo()) {
                ganador.enviarMensaje(otro, "COORDINATOR", registro);
            }
        }
    }
}
