# Práctica 10: Algoritmo Bully

Práctica APE Nro. 010 de Sistemas Distribuidos (docente José Guamán). Simulamos en Java la elección de coordinador con el algoritmo Bully. Se crean los procesos P1 a P5 con P5 como coordinador, después P5 falla, P2 detecta que no responde y empieza la elección, y al final P4 queda como nuevo coordinador. El programa registra cada mensaje ELECTION, OK y COORDINATOR con su tiempo y compara cuántos mensajes hacen falta con 5, 10, 20 y 50 procesos.

El informe completo está en `Informe_APE10_Bully.pdf`.

## Archivos

```text
practica-10/
├── Main.java           # prueba del entorno (parte 1), crea P1 a P5
├── Proceso.java        # proceso con ID, estado activo/inactivo y envío de mensajes
├── Registro.java       # guarda y cuenta los mensajes (retardo de 2 ms y timeout de 50 ms)
├── SistemaBully.java   # lista de procesos, falla, detección y elección
├── Bully.java          # partes 2, 3 y 4 y la comparación con distintos números de procesos
└── Informe_APE10_Bully.pdf
```

## Cómo ejecutarlo

Se necesita Java 21 (lo probamos con OpenJDK Temurin 21.0.13 en Debian 12).

Prueba del entorno:

```bash
javac Main.java
java Main
```

Simulación completa:

```bash
javac Proceso.java Registro.java SistemaBully.java Bully.java
java Bully
```

## Resultados

Con 5 procesos, después de la falla de P5 hubo 6 mensajes ELECTION, 3 OK y 3 COORDINATOR, 12 en total, y el nuevo coordinador fue P4. Los tiempos cambian un poco en cada ejecución.

| n | ELECTION | OK | COORDINATOR | Total | Coordinador |
|---|---|---|---|---|---|
| 5 | 6 | 3 | 3 | 12 | P4 |
| 10 | 36 | 28 | 8 | 72 | P9 |
| 20 | 171 | 153 | 18 | 342 | P19 |
| 50 | 1176 | 1128 | 48 | 2352 | P49 |

Con 10 veces más procesos los mensajes suben de 12 a 2352, porque cada proceso que recibe un ELECTION hace su propia elección y le escribe a todos los que tienen un ID mayor.
