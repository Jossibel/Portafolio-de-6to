public class Main {

    // Cada objeto de esta clase representa un proceso del sistema distribuido
    static class Proceso {
        int id;

        Proceso(int id) {
            this.id = id;
        }

        void mostrar() {
            System.out.println("Proceso P" + id + " creado");
        }
    }

    public static void main(String[] args) {
        System.out.println("Practica Bully - prueba del entorno");

        for (int i = 1; i <= 5; i++) {
            Proceso p = new Proceso(i);
            p.mostrar();
        }
    }
}
