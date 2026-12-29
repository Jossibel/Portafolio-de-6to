# Práctica 2: Comunicación cliente-servidor con archivos

Práctica APE Nro. 002 de Sistemas Distribuidos (docente José Guamán). Un cliente y un servidor en Python que se comunican por medio de dos archivos de texto. El cliente escribe un mensaje, el servidor lo pasa a mayúsculas y deja la respuesta en otro archivo.

El informe completo está en `Informe_APE2_Cliente_Servidor.pdf`.

## Cómo ejecutarlo

Se necesita Python 3. Primero el servidor y después el cliente, cada uno en una terminal:

```bash
python3 servidor/servidor.py
python3 cliente/cliente.py
```

Los mensajes se guardan en la carpeta `comunicacion`. Para terminar se escribe `salir` en el cliente y se presiona Ctrl+C en el servidor.
