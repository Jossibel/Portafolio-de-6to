# Práctica 11 — Tolerancia a Fallas Bizantinas (BFT)

Microservicio `servicio-consenso` para el proyecto final de la Unidad 1, SyncChat. Tiene la elección de coordinador con el algoritmo Bully de la Práctica 10 y una votación para la decisión "Aprobar Transacción" donde se pueden marcar nodos bizantinos. La práctica se ejecuta desde la terminal con el script `consola-bft.sh`.

El informe completo está en `Informe_APE11_BFT.pdf`.

## Cómo funciona

1. Se crea un escenario con N nodos (mínimo 4) y se eligen cuáles son bizantinos.
2. Con el algoritmo Bully se elige como coordinador al nodo activo con el ID más alto.
3. En cada ronda los nodos honestos votan SI a todos y los bizantinos mandan SI a unos nodos y NO a otros.
4. Cada nodo decide con la mayoría de los votos que recibió y le reporta su decisión al coordinador, que saca la decisión final.
5. Se registran los votos recibidos, la decisión final y las inconsistencias: nodos que mandaron votos contradictorios y nodos honestos que no llegaron a la misma decisión.
6. La comparación repite 20 rondas con 4 y 7 nodos y con 0, 1 y 2 bizantinos, y arma un gráfico con JFreeChart.

## Estructura

```text
practica-11/
└── servicio-consenso/
    ├── consola-bft.sh                  # cliente de terminal (curl + jq)
    ├── Dockerfile
    ├── pom.xml
    └── src/
        ├── main/java/com/syncchat/consenso/
        │   ├── controlador/ConsensoControlador.java
        │   ├── modelo/                 # Nodo, ResultadoEleccion, ResultadoRonda, FilaComparacion
        │   ├── servicio/EleccionBully.java
        │   ├── servicio/ConsensoBft.java
        │   ├── servicio/GraficoConsenso.java
        │   ├── servicio/ServicioConsenso.java
        │   └── ServicioConsensoApplication.java
        └── test/java/com/syncchat/consenso/ConsensoBftTest.java
```

## Integración con SyncChat

El servicio se copia en `backend/microservicios/servicio-consenso` del repositorio de SyncChat y se agregan dos cosas.

Ruta en `backend/gateway/src/main/resources/application.yml`:

```yaml
        - id: consenso
          uri: ${CONSENSO_SERVICE_URL:http://localhost:8086}
          predicates: [Path=/api/consenso/**]
```

Servicio en `backend/infraestructura/docker-compose.yml`, y en el gateway la variable `CONSENSO_SERVICE_URL: http://servicio-consenso:8086`:

```yaml
  servicio-consenso:
    build: ../microservicios/servicio-consenso
    container_name: syncchat-consenso
    environment:
      PORT: 8086
    ports:
      - "${CONSENSO_PORT_HOST:-8086}:8086"
    healthcheck:
      test: ["CMD", "curl", "-fsS", "http://localhost:8086/actuator/health"]
      interval: 10s
      timeout: 5s
      retries: 12
      start_period: 40s
```

## Ejecución

```bash
cd SyncChat-
docker compose -f backend/infraestructura/docker-compose.yml up --build -d
cd backend/microservicios/servicio-consenso
```

El script usa por defecto `http://localhost:18080/api/consenso`, porque en mi computador el gateway está publicado en el puerto 18080. Si el gateway está en otro puerto se cambia con la variable `API`, por ejemplo `API=http://localhost:8080/api/consenso ./consola-bft.sh estado`.

| Comando | Qué hace |
|---|---|
| `./consola-bft.sh configurar 4` | 4 nodos sin bizantinos |
| `./consola-bft.sh configurar 4 2,3` | 4 nodos con N2 y N3 bizantinos |
| `./consola-bft.sh eleccion 1` | elección Bully iniciada por N1 |
| `./consola-bft.sh desactivar 4` / `activar 4` | apaga o enciende un nodo |
| `./consola-bft.sh estado` | nodos y coordinador actual |
| `./consola-bft.sh rondas 3` | 3 rondas de votación |
| `./consola-bft.sh comparar` | tabla con 0, 1 y 2 bizantinos |
| `./consola-bft.sh grafico` | guarda el gráfico en `grafico-consenso.png` |

## Pruebas

```bash
cd servicio-consenso
docker run --rm -v "$PWD":/app -w /app maven:3.9-eclipse-temurin-21 mvn test
```

## API

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/consenso/estado` | nodos, coordinador y si se cumple N ≥ 3f + 1 |
| POST | `/api/consenso/configurar` | cuerpo `{"nodos": 4, "bizantinos": [2, 3]}` |
| POST | `/api/consenso/nodos/{id}/estado?activo=false` | desactiva o activa un nodo |
| POST | `/api/consenso/eleccion?iniciador=1` | elección Bully |
| POST | `/api/consenso/rondas?cantidad=3` | rondas de consenso |
| GET | `/api/consenso/comparacion?rondas=20` | comparación con 4 y 7 nodos |
| GET | `/api/consenso/grafico?rondas=20` | gráfico PNG (JFreeChart) |
