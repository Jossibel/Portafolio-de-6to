# Algoritmo de Berkeley - Coordinador (PC1)
# Ejecutar: sudo python3 berkeley_coordinador.py
import json
import socket

from config import NODOS, PUERTO_BERKELEY
from reloj import ahora, cambiar_hora, texto

conexiones = {}
for numero in NODOS:
    if numero != 1:
        c = socket.create_connection((NODOS[numero], PUERTO_BERKELEY))
        c.setsockopt(socket.IPPROTO_TCP, socket.TCP_NODELAY, 1)
        conexiones[numero] = (c, c.makefile("r"))


def enviar(numero, mensaje):
    conexiones[numero][0].sendall((json.dumps(mensaje) + "\n").encode())


def pedir_diferencias():
    # Diferencia de cada reloj respecto al del coordinador
    diferencias = {1: 0.0}
    print(f"  PC1: hora {texto(ahora())}  diferencia +0.000000 s")
    for numero in conexiones:
        inicio = ahora()
        enviar(numero, {"tipo": "PEDIR_HORA"})
        hora = json.loads(conexiones[numero][1].readline())["hora"]
        fin = ahora()
        rtt = fin - inicio
        # Sumo RTT/2 para que el viaje por la red no parezca atraso del reloj
        diferencias[numero] = (hora + rtt / 2) - fin
        print(f"  PC{numero}: hora {texto(hora)}  diferencia {diferencias[numero]:+.6f} s"
              f"  (RTT {rtt * 1000:.3f} ms)")
    return diferencias


print("1) Pido la hora a todos")
diferencias = pedir_diferencias()

promedio = sum(diferencias.values()) / len(diferencias)
print(f"\n2) Promedio de las diferencias = {promedio:+.6f} s")
print(f"   Hora promedio = {texto(ahora() + promedio)}")

print("\n3) Envio el ajuste a cada uno")
for numero in conexiones:
    ajuste = promedio - diferencias[numero]
    enviar(numero, {"tipo": "AJUSTE", "sumar": ajuste})
    conexiones[numero][1].readline()  # espero la confirmacion
    print(f"  PC{numero}: ajusta tu reloj sumando {ajuste:+.6f} segundos")
cambiar_hora(ahora() + promedio)
print(f"  PC1: ajusto mi reloj sumando {promedio:+.6f} segundos")

print("\n4) Verifico como quedaron los relojes")
pedir_diferencias()

for c, _ in conexiones.values():
    c.close()
