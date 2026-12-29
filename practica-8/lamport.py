# Chat con relojes logicos de Lamport
# Ejecutar en cada maquina con su numero: python3 lamport.py 1
import json
import socket
import sys
import threading

from config import NODOS, PUERTO_LAMPORT

yo = int(sys.argv[1])
contador = 0
candado = threading.Lock()  # el hilo que recibe y el que envia usan el mismo contador

sock = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
sock.bind((NODOS[yo], PUERTO_LAMPORT))


def recibir():
    global contador
    while True:
        datos, _ = sock.recvfrom(4096)
        m = json.loads(datos)
        with candado:
            anterior = contador
            contador = max(contador, m["L"]) + 1
            print(f"[L={contador}] RECIBO de PC{m['de']}: \"{m['texto']}\" "
                  f"-> max({anterior}, {m['L']}) + 1 = {contador}")


def enviar(destino, texto):
    global contador
    with candado:
        contador += 1
        mensaje = {"de": yo, "L": contador, "texto": texto}
        sock.sendto(json.dumps(mensaje).encode(), (NODOS[destino], PUERTO_LAMPORT))
        print(f"[L={contador}] ENVIO a PC{destino}: \"{texto}\"")


threading.Thread(target=recibir, daemon=True).start()
print(f"PC{yo} lista, contador = 0")
print("Para enviar escribe: numero_de_PC mensaje   (ej: 2 hola). Para salir: salir")

while True:
    try:
        linea = input().strip()
    except (EOFError, KeyboardInterrupt):
        break
    if linea == "salir":
        break
    partes = linea.split(" ", 1)
    if len(partes) == 2 and partes[0].isdigit() and int(partes[0]) in NODOS and int(partes[0]) != yo:
        enviar(int(partes[0]), partes[1])
    elif linea:
        print("Formato: numero_de_PC mensaje")
