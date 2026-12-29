# Portafolio de 6to ciclo: Sistemas Distribuidos

Prácticas APE de la asignatura Sistemas Distribuidos, carrera de Computación de la Universidad Nacional de Loja.

- Estudiante: Jossibel Pérez
- Ciclo: 6to, paralelo A
- Docente: José O. Guamán Q.

Cada práctica está en su carpeta, con el código y un README que explica qué hace y cómo ejecutarla.

## Prácticas

| Práctica | Tema | Tecnologías |
|---|---|---|
| [Práctica 1](practica-1) | Arquitecturas de un sistema distribuido | Teórica, solo informe |
| [Práctica 2](practica-2) | Comunicación cliente-servidor con archivos | Python |
| [Práctica 3](practica-3) | Sincronización de procesos con semáforos y mutex | Java 17, Spring Boot, JavaScript |
| [Práctica 4](practica-4) | IPC con colas, sockets TCP y agente de IA | Python |
| [Práctica 5](practica-5) | Mensajería con MQTT y RabbitMQ | Python, Docker, SQLite |
| [Práctica 6](practica-6) | Microservicio con RabbitMQ y API REST | Java 17, Spring Boot, Python, Docker |
| [Práctica 7](practica-7) | Comparación de algoritmos de sincronización | Teórica, solo informe |
| [Práctica 8](practica-8) | Sincronización de relojes: Cristian, Berkeley, Lamport y vectores | Python, Wireshark |
| [Práctica 9](practica-9) | Exclusión mutua distribuida | Python |
| [Práctica 10](practica-10) | Elección de coordinador con el algoritmo Bully | Java 21 |
| [Práctica 11](practica-11) | Tolerancia a fallas bizantinas (BFT) | Java 21, Spring Boot, Docker |

## Cómo ejecutar una práctica

Primero se descarga el repositorio y se entra a la carpeta de la práctica:

```bash
git clone https://github.com/Jossibel/Portafolio-de-6to.git
cd Portafolio-de-6to/practica-10
```

Estas son las que necesitan menos pasos:

| Práctica | Comando |
|---|---|
| 2 | `python3 servidor/servidor.py` y, en otra terminal, `python3 cliente/cliente.py` |
| 9 | `python3 algoritmos_exclusion.py` |
| 10 | `javac Proceso.java Registro.java SistemaBully.java Bully.java` y después `java Bully` |

Las demás necesitan levantar servicios o varias terminales. Los pasos están en el README de cada carpeta.

## Requisitos

- Python 3
- Java 17 para las prácticas 3 y 6, y Java 21 para las prácticas 10 y 11
- Maven
- Docker con Docker Compose para las prácticas 5, 6 y 11

Las prácticas se probaron en Debian 12.
