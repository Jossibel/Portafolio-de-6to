# Algoritmo de Cristian - Servidor de tiempo (PC1)
import json
import socket
import threading

from config import PUERTO_CRISTIAN
from reloj import ahora, texto


def atender(conexion, direccion):
    conexion.setsockopt(socket.IPPROTO_TCP, socket.TCP_NODELAY, 1)
    with conexion, conexion.makefile("r") as entrada:
        for linea in entrada:
            t2 = ahora()
            conexion.sendall((json.dumps({"tipo": "RESPUESTA", "t2": t2}) + "\n").encode())
            print(f"Solicitud de {direccion[0]} -> respondo t2 = {texto(t2)}")


servidor = socket.create_server(("", PUERTO_CRISTIAN))
print(f"Servidor de tiempo escuchando en el puerto {PUERTO_CRISTIAN} (Ctrl+C para salir)")
try:
    while True:
        conexion, direccion = servidor.accept()
        threading.Thread(target=atender, args=(conexion, direccion), daemon=True).start()
except KeyboardInterrupt:
    print("\nServidor detenido")
