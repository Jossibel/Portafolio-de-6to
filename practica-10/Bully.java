public class Bully {

    public static void main(String[] args) {

        // ===== Parte 2: Implementacion basica =====
        System.out.println("===== PARTE 2: Implementacion basica =====");
        SistemaBully sistema = new SistemaBully(5);
        System.out.println("Procesos creados (P5 es el coordinador inicial):");
        sistema.mostrarProcesos();

        // ===== Parte 3: Simulacion de falla del coordinador =====
        System.out.println();
        System.out.println("===== PARTE 3: Falla del coordinador =====");
        sistema.desactivar(5);
        System.out.println("Se desactiva P5 (coordinador)");
        sistema.mostrarProcesos();

        System.out.println();
        if (sistema.detectarFalla(2)) {
            System.out.println("P2 intenta comunicarse con el coordinador P5 y no recibe respuesta");
            System.out.println("P2 detecta la falla y comienza la eleccion");
            System.out.println();
            System.out.println("Registro de mensajes:");
            Registro registro = sistema.iniciarEleccion(2, true);

            // ===== Parte 4: Analisis de resultados =====
            System.out.println();
            System.out.println("===== PARTE 4: Analisis de resultados =====");
            System.out.println("Mensajes ELECTION    : " + registro.getElection());
            System.out.println("Mensajes OK          : " + registro.getOk());
            System.out.println("Mensajes COORDINATOR : " + registro.getCoordinator());
            System.out.println("Total de mensajes    : " + registro.getTotal());
            System.out.println("Nuevo coordinador    : P" + sistema.getCoordinador());
            System.out.println("Tiempo de convergencia: " + registro.tiempoTranscurrido() + " ms");
            System.out.println();
            System.out.println("Estado final:");
            sistema.mostrarProcesos();
        }

        // Comparacion con diferente numero de procesos
        System.out.println();
        System.out.println("Comparacion con diferente numero de procesos");
        System.out.println("(falla el de mayor ID y P2 detecta la falla)");
        System.out.println(" n  | ELECTION |  OK  | COORDINATOR | Total | Coordinador | Tiempo (ms)");
        System.out.println("----+----------+------+-------------+-------+-------------+------------");
        int[] cantidades = {5, 10, 20, 50};
        for (int n : cantidades) {
            SistemaBully s = new SistemaBully(n);
            s.desactivar(n);
            Registro r = s.iniciarEleccion(2, false);
            System.out.printf("%3d | %8d | %4d | %11d | %5d | %11s | %10d%n",
                    n, r.getElection(), r.getOk(), r.getCoordinator(), r.getTotal(),
                    "P" + s.getCoordinador(), r.tiempoTranscurrido());
        }
    }
}
