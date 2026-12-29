# Algoritmo de Berkeley - Esclavo (PC2 y PC3)
# Ejecutar: sudo python3 berkeley_esclavo.py
import json
import socket

from config import PUERTO_BERKELEY
from reloj import ahora, cambiar_hora, texto

servidor = socket.create_server(("", PUERTO_BERKELEY))
print("Esclavo esperando al coordinador...")
conexion, direccion = servidor.accept()
conexion.setsockopt(socket.IPPROTO_TCP, socket.TCP_NODELAY, 1)

for linea in conexion.makefile("r"):
    mensaje = json.loads(linea)
    if mensaje["tipo"] == "PEDIR_HORA":
        hora = ahora()
        conexion.sendall((json.dumps({"tipo": "HORA", "hora": hora}) + "\n").encode())
        print(f"El coordinador pidio la hora, respondo {texto(hora)}")
    elif mensaje["tipo"] == "AJUSTE":
        antes = ahora()
        cambiar_hora(antes + mensaje["sumar"])
        conexion.sendall((json.dumps({"tipo": "OK"}) + "\n").encode())
        print(f"Ajuste recibido: sumar {mensaje['sumar']:+.6f} s")
        print(f"  antes: {texto(antes)}  ->  ahora: {texto(ahora())}")

print("Coordinador desconectado, fin.")
