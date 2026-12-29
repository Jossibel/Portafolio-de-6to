# Servidor: revisa entrada_servidor.txt y escribe la respuesta en salida_servidor.txt
import time
from pathlib import Path

CARPETA = Path(__file__).resolve().parent.parent / "comunicacion"
ENTRADA = CARPETA / "entrada_servidor.txt"
SALIDA = CARPETA / "salida_servidor.txt"

CARPETA.mkdir(exist_ok=True)
if not ENTRADA.exists():
    ENTRADA.touch()

# Si el ultimo mensaje ya tiene respuesta, no se vuelve a procesar
ultima = 0
if SALIDA.exists() and SALIDA.stat().st_mtime_ns > ENTRADA.stat().st_mtime_ns:
    ultima = ENTRADA.stat().st_mtime_ns

print("Servidor activo, esperando mensajes (Ctrl+C para salir)")
try:
    while True:
        modificado = ENTRADA.stat().st_mtime_ns
        if modificado != ultima:
            mensaje = ENTRADA.read_text(encoding="utf-8").strip()
            if mensaje:  # si el archivo esta vacio no hace nada
                respuesta = mensaje.upper()
                SALIDA.write_text(respuesta, encoding="utf-8")
                ultima = modificado
                print(f"[{time.strftime('%H:%M:%S')}] Recibido: {mensaje}  ->  Respuesta: {respuesta}")
        time.sleep(0.5)
except KeyboardInterrupt:
    print("\nServidor detenido")
