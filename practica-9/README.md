# Práctica 9: Algoritmos de exclusión mutua

Práctica APE Nro. 009 de Sistemas Distribuidos (docente José Guamán). Ejecutamos y comparamos tres algoritmos de exclusión mutua distribuida: Servidor Centralizado, Ricart y Agrawala, y Anillo de Token. Cada nodo es un proceso de `multiprocessing` y los mensajes entre ellos van por colas `multiprocessing.Queue`. Después hicimos una copia del anillo donde el Nodo 0 pide la sección crítica todo el tiempo, para ver si los otros nodos se quedaban sin entrar.

El informe completo está en `Informe_APE9_Exclusion_Mutua.pdf`.

## Archivos

```text
practica-9/
├── algoritmos_exclusion.py   # código de la guía con los tres algoritmos
├── algoritmos_inanicion.py   # copia con el Nodo 0 pidiendo la SC siempre (experimento de inanición)
└── Informe_APE9_Exclusion_Mutua.pdf
```

## Cómo ejecutarlo

Solo se necesita Python 3.8 o superior, porque usa librerías estándar (`multiprocessing`, `queue`, `time`, `random`). Nosotros lo probamos con Python 3.11.2 en Linux.

```bash
python3 algoritmos_exclusion.py
```

El programa muestra un menú y se elige el algoritmo:

```text
1. Servidor Centralizado
2. Ricart y Agrawala
3. Anillo de Token
```

Para el experimento de inanición se corre la copia y se elige la opción 3:

```bash
python3 algoritmos_inanicion.py
```

En esa copia cambiamos la función `token_ring_node`: cada nodo da 5 vueltas en lugar de 2, el Nodo 0 siempre quiere la SC y espera solo 0,01 s fuera de ella. Aun así los nodos 1 y 2 siguieron entrando en cada vuelta, porque el token tiene que pasar por ellos antes de volver al Nodo 0.

## Resultados

| Algoritmo | Mensajes para entrar a la SC | Inanición | Punto único de falla |
|---|---|---|---|
| Servidor Centralizado | 3 (REQUEST, GRANT y RELEASE) | No | El servidor |
| Ricart y Agrawala | 2(N-1), con 3 nodos son 4 | No | Cualquier nodo que falle deja a los demás esperando su REPLY |
| Anillo de Token | De 0 a N-1 pasos del token | No | El token o un nodo del anillo |
