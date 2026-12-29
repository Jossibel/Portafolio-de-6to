# Chat con vectores de tiempo, detecta mensajes concurrentes
# Ejecutar en cada maquina con su numero: python3 vectores.py 1
import json
import socket
import sys
import threading

from config import NODOS, PUERTO_VECTORES

yo = int(sys.argv[1])
vector = [0] * len(NODOS)  # una posicion por cada PC
recibidos = []             # mensajes anteriores, para compararlos
candado = threading.Lock()

sock = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
sock.bind((NODOS[yo], PUERTO_VECTORES))


def menor_o_igual(a, b):
    for i in range(len(a)):
        if a[i] > b[i]:
            return False
    return True


def comparar(a, b):
    if menor_o_igual(a, b):
        return "el primero paso ANTES que el segundo"
    if menor_o_igual(b, a):
        return "el segundo paso ANTES que el primero"
    return "son CONCURRENTES (ninguno es mayor)"


def recibir():
    while True:
        datos, _ = sock.recvfrom(4096)
        m = json.loads(datos)
        v = m["V"]
        with candado:
            anterior = vector.copy()
            for i in range(len(vector)):
                vector[i] = max(vector[i], v[i])
            vector[yo - 1] += 1
            print(f"{vector} RECIBO de PC{m['de']}: \"{m['texto']}\" con V={v} (yo tenia {anterior})")
            for r in recibidos:
                print(f"    PC{r['de']} {r['V']} y PC{m['de']} {v}: {comparar(r['V'], v)}")
            recibidos.append(m)


def enviar(destino, texto):
    with candado:
        vector[yo - 1] += 1
        mensaje = {"de": yo, "V": vector, "texto": texto}
        sock.sendto(json.dumps(mensaje).encode(), (NODOS[destino], PUERTO_VECTORES))
        print(f"{vector} ENVIO a PC{destino}: \"{texto}\"")


threading.Thread(target=recibir, daemon=True).start()
print(f"PC{yo} lista, vector = {vector}")
print("Para enviar: numero_de_PC mensaje (ej: 3 hola). Evento local: local. Para salir: salir")

while True:
    try:
        linea = input().strip()
    except (EOFError, KeyboardInterrupt):
        break
    if linea == "salir":
        break
    partes = linea.split(" ", 1)
    if linea == "local":
        with candado:
            vector[yo - 1] += 1
            print(f"{vector} EVENTO LOCAL")
    elif len(partes) == 2 and partes[0].isdigit() and int(partes[0]) in NODOS and int(partes[0]) != yo:
        enviar(int(partes[0]), partes[1])
    elif linea:
        print("Formato: numero_de_PC mensaje")
