# Algoritmo de Cristian - Cliente (PC2 y PC3)
# Ejecutar: sudo python3 cristian_cliente.py
import json
import socket

from config import NODOS, PUERTO_CRISTIAN
from reloj import ahora, cambiar_hora, texto


def pedir_hora(conexion, entrada):
    t1 = ahora()
    conexion.sendall((json.dumps({"tipo": "SOLICITUD", "t1": t1}) + "\n").encode())
    respuesta = json.loads(entrada.readline())
    t3 = ahora()
    return t1, respuesta["t2"], t3


conexion = socket.create_connection((NODOS[1], PUERTO_CRISTIAN))
conexion.setsockopt(socket.IPPROTO_TCP, socket.TCP_NODELAY, 1)
entrada = conexion.makefile("r")

input("Conectado a PC1. Presiona Enter para pedir la hora... ")
t1, t2, t3 = pedir_hora(conexion, entrada)
rtt = t3 - t1
delay = rtt / 2
nuevo_tiempo = t2 + delay
offset = nuevo_tiempo - t3
# Sumo lo que tardo el programa desde t3 hasta este momento
cambiar_hora(nuevo_tiempo + (ahora() - t3))

print(f"t1 (envio)       = {texto(t1)}")
print(f"t2 (servidor)    = {texto(t2)}")
print(f"t3 (recepcion)   = {texto(t3)}")
print(f"RTT = t3 - t1    = {rtt * 1000:.3f} ms")
print(f"Delay = RTT / 2  = {delay * 1000:.3f} ms")
print(f"Nuevo tiempo     = {texto(nuevo_tiempo)}")
print(f"Offset aplicado  = {offset:+.6f} s")

# Registro: vuelvo a preguntar para comparar mi hora ajustada con el servidor
t1, t2, t3 = pedir_hora(conexion, entrada)
diferencia = t3 - (t2 + (t3 - t1) / 2)
print(f"Diferencia con el servidor despues del ajuste = {diferencia * 1000:+.3f} ms")

conexion.close()
