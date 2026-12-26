# Práctica 7: Análisis comparativo de algoritmos de sincronización

Práctica APE Nro. 007 de Sistemas Distribuidos (docente José Guamán). Es una práctica teórica, sin código. Investigamos los conceptos de concurrencia, sincronización, sección crítica, exclusión mutua y espera activa, y analizamos los algoritmos de Peterson y Dekker, los semáforos y el mutex. Después armamos una tabla comparativa que incluye también monitores, spinlocks, Lamport y Ricart-Agrawala, y decidimos cuál conviene para sistemas multicore, sistemas distribuidos y aplicaciones de tiempo real.

El informe completo está en `Informe_APE7_Algoritmos_Sincronizacion.pdf`.

## Archivos

```text
practica-7/
└── Informe_APE7_Algoritmos_Sincronizacion.pdf
```

## Contenido del informe

- Parte 1: investigación teórica de los conceptos, con el pseudocódigo de Peterson y Dekker, semáforos y mutex.
- Parte 2: tabla comparativa por número de procesos, complejidad, consumo de CPU, escalabilidad, facilidad de implementación y aplicaciones prácticas.
- Parte 3: el algoritmo más eficiente para cada escenario, ventajas y desventajas de cada mecanismo y conclusiones personales.
- Respuestas a las diez preguntas de control.

## Resumen

| Escenario | Mecanismo que elegimos | Por qué |
|---|---|---|
| Sistemas multicore | Mutex (spinlock si la sección crítica es muy corta) | El hilo que espera se bloquea y no gasta CPU |
| Sistemas distribuidos | Ricart-Agrawala | Usa 2(N-1) mensajes por entrada, frente a 3(N-1) de Lamport |
| Tiempo real | Mutex con herencia de prioridad | Evita la inversión de prioridad, como la del Mars Pathfinder en 1997 |
