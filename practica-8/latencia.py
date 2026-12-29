# Mide el RTT entre dos maquinas con TCP y con UDP (no cambia la hora)
# En PC1:  python3 latencia.py servidor
# En PC2:  python3 latencia.py tcp     o     python3 latencia.py udp
import socket
import sys
import threading
import time

from config import NODOS, PUERTO_LATENCIA

MUESTRAS = 40
modo = sys.argv[1]


def eco_tcp():
    servidor = socket.create_server(("", PUERTO_LATENCIA))
    while True:
        conexion, _ = servidor.accept()
        conexion.setsockopt(socket.IPPROTO_TCP, socket.TCP_NODELAY, 1)
        with conexion:
            while datos := conexion.recv(1024):
                conexion.sendall(datos)


if modo == "servidor":
    threading.Thread(target=eco_tcp, daemon=True).start()
    udp = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
    udp.bind(("", PUERTO_LATENCIA))
    print("Servidor de latencia listo en TCP y UDP (Ctrl+C para salir)")
    try:
        while True:
            datos, origen = udp.recvfrom(1024)
            udp.sendto(datos, origen)
    except KeyboardInterrupt:
        print("\nServidor detenido")
else:
    tipo = socket.SOCK_STREAM if modo == "tcp" else socket.SOCK_DGRAM
    s = socket.socket(socket.AF_INET, tipo)
    if modo == "tcp":
        s.setsockopt(socket.IPPROTO_TCP, socket.TCP_NODELAY, 1)
    s.settimeout(5)
    s.connect((NODOS[1], PUERTO_LATENCIA))
    tiempos = []
    for i in range(1, MUESTRAS + 1):
        inicio = time.perf_counter()
        s.send(f"muestra {i}".encode())
        s.recv(1024)
        rtt = (time.perf_counter() - inicio) * 1000
        tiempos.append(rtt)
        print(f"{modo.upper()} muestra {i:2}: RTT = {rtt:.3f} ms")
        time.sleep(0.25)
    print(f"Minimo = {min(tiempos):.3f} ms   Promedio = {sum(tiempos) / len(tiempos):.3f} ms   "
          f"Maximo = {max(tiempos):.3f} ms")
