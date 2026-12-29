# Práctica 8: Sincronización de relojes

Práctica APE Nro. 008 de Sistemas Distribuidos (docente José Guamán). Son cuatro algoritmos en Python para sincronizar u ordenar eventos entre máquinas: Cristian y Berkeley con relojes físicos, Lamport y vectores de tiempo con relojes lógicos. Se probaron en tres máquinas, mi computadora y dos virtuales, y los paquetes se grabaron para analizarlos en Wireshark.

El informe completo está en `Informe_APE8_Sincronizacion_Relojes.pdf`.

## Archivos

```text
practica-8/
├── config.py                 # IP y puertos de las tres máquinas
├── reloj.py                  # leer y cambiar la hora del sistema
├── cristian_servidor.py      # servidor de tiempo (PC1)
├── cristian_cliente.py       # calcula RTT, delay y offset, y ajusta el reloj
├── berkeley_coordinador.py   # pide las horas, saca el promedio y envía los ajustes (PC1)
├── berkeley_esclavo.py       # responde su hora y aplica el ajuste
├── lamport.py                # chat con contador lógico
├── vectores.py               # chat con vectores, detecta mensajes concurrentes
├── latencia.py               # mide el RTT con TCP y UDP
└── *.pcap                    # una captura por algoritmo y una de latencia
```

## Red

| Máquina | IP | Rol |
|---|---|---|
| PC1 | 192.168.1.10 | servidor y coordinador |
| PC2 | 192.168.1.11 | cliente y esclavo |
| PC3 | 192.168.1.12 | cliente y esclavo |

Si cambian las IP, se editan solo en `config.py`.

## Cómo ejecutarlo

Se necesita Linux y Python 3 (probado en Debian 12). Cristian y Berkeley usan `sudo` porque cambian la hora del sistema. Antes hay que apagar la hora automática en las tres máquinas:

```bash
sudo timedatectl set-ntp false
```

Cristian:

```bash
python3 cristian_servidor.py          # PC1
sudo python3 cristian_cliente.py      # PC2 y PC3
```

Berkeley, primero los esclavos:

```bash
sudo python3 berkeley_esclavo.py      # PC2 y PC3
sudo python3 berkeley_coordinador.py  # PC1
```

Lamport y vectores, con el número de cada máquina (1, 2 o 3):

```bash
python3 lamport.py 1
python3 vectores.py 1
```

Latencia:

```bash
python3 latencia.py servidor          # PC1
python3 latencia.py udp               # PC2, también con tcp
```

Al terminar se vuelve a activar la hora automática con `sudo timedatectl set-ntp true`.

## Resultados

| Algoritmo | Resultado |
|---|---|
| Cristian | PC2 estaba 5 minutos atrasada y quedó a 0,301 ms del servidor |
| Berkeley | Los tres relojes pasaron al promedio, 10:01:53 |
| Lamport | En los 9 mensajes el contador de quien recibe quedó mayor que el del envío |
| Vectores | [0, 1, 0] y [1, 0, 0] salieron como concurrentes |

En Berkeley, PC3 tenía 100 ms de retraso solo en la vuelta y quedó unos 50 ms adelantada, porque el algoritmo supone que la ida y la vuelta tardan lo mismo.
