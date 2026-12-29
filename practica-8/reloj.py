# Funciones para leer y cambiar la hora del sistema
import time
from datetime import datetime


def ahora():
    return time.time()


def texto(t):
    return datetime.fromtimestamp(t).strftime("%H:%M:%S.%f")


def cambiar_hora(nueva):
    # Solo funciona en Linux y con sudo
    time.clock_settime(time.CLOCK_REALTIME, nueva)
