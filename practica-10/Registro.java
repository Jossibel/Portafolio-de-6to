import java.util.ArrayList;
import java.util.List;

// Guarda todos los mensajes que se intercambian durante la eleccion
public class Registro {

    public static final int RETARDO_RED_MS = 2;  // tiempo que tarda un mensaje
    public static final int TIMEOUT_MS = 50;     // tiempo de espera de una respuesta

    private List<String> mensajes = new ArrayList<>();
    private int election = 0;
    private int ok = 0;
    private int coordinator = 0;
    private long inicio;
    private boolean imprimir;

    public Registro(boolean imprimir) {
        this.imprimir = imprimir;
        this.inicio = System.currentTimeMillis();
    }

    public void anotar(int origen, int destino, String tipo, boolean recibido) {
        long t = System.currentTimeMillis() - inicio;
        String linea = String.format("[%5d ms] P%d -> P%d : %s", t, origen, destino, tipo);
        if (!recibido) {
            linea += "   (sin respuesta, P" + destino + " inactivo)";
        }
        mensajes.add(linea);
        if (imprimir) {
            System.out.println(linea);
        }

        if (tipo.equals("ELECTION")) election++;
        else if (tipo.equals("OK")) ok++;
        else if (tipo.equals("COORDINATOR")) coordinator++;
    }

    public void nota(String texto) {
        if (imprimir) {
            System.out.println("           " + texto);
        }
    }

    public long tiempoTranscurrido() {
        return System.currentTimeMillis() - inicio;
    }

    public int getElection() { return election; }
    public int getOk() { return ok; }
    public int getCoordinator() { return coordinator; }
    public int getTotal() { return election + ok + coordinator; }
    public List<String> getMensajes() { return mensajes; }
}
