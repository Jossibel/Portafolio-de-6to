public class Proceso {

    private int id;
    private boolean activo;
    private boolean coordinador;

    public Proceso(int id) {
        this.id = id;
        this.activo = true;
        this.coordinador = false;
    }

    // Envia un mensaje a otro proceso. Devuelve true si el destino lo recibio
    // (si el destino esta inactivo el mensaje se pierde y no hay respuesta)
    public boolean enviarMensaje(Proceso destino, String tipo, Registro registro) {
        registro.anotar(this.id, destino.getId(), tipo, destino.isActivo());
        try {
            Thread.sleep(Registro.RETARDO_RED_MS); // retardo simulado de la red
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return destino.isActivo();
    }

    public int getId() {
        return id;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public boolean isCoordinador() {
        return coordinador;
    }

    public void setCoordinador(boolean coordinador) {
        this.coordinador = coordinador;
    }

    public String getEstado() {
        return activo ? "activo" : "inactivo";
    }
}
