# Cliente: escribe el mensaje en entrada_servidor.txt y lee la respuesta de salida_servidor.txt
import time
from pathlib import Path

CARPETA = Path(__file__).resolve().parent.parent / "comunicacion"
ENTRADA = CARPETA / "entrada_servidor.txt"
SALIDA = CARPETA / "salida_servidor.txt"

LATENCIA = 2  # segundos de espera antes de leer
INTENTOS = 5  # veces que revisa si ya hay respuesta


def fecha_salida():
    return SALIDA.stat().st_mtime_ns if SALIDA.exists() else 0


CARPETA.mkdir(exist_ok=True)
print("Cliente listo. Escribe salir para terminar.")
while True:
    mensaje = input("\nMensaje: ").strip()
    if mensaje == "salir":
        break
    if not mensaje:
        print("El mensaje no puede estar vacio")
        continue

    anterior = fecha_salida()
    ENTRADA.write_text(mensaje, encoding="utf-8")
    print("Mensaje enviado, esperando respuesta...")

    for i in range(INTENTOS):
        time.sleep(LATENCIA)
        if fecha_salida() != anterior:
            print("Respuesta:", SALIDA.read_text(encoding="utf-8"))
            break
    else:
        print("El servidor no respondio. Revisa que este ejecutandose.")
