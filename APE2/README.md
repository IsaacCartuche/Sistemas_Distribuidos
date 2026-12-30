# APE 2 — Arquitectura Cliente-Servidor con Comunicación por Archivos

## Objetivo
Comprender la arquitectura de sistemas distribuidos mediante el desarrollo independiente de sus componentes (cliente y servidor) comunicados a través de un canal compartido basado en archivos de texto.

## Problema que resuelve
Demostrar cómo dos componentes de un sistema distribuido pueden intercambiar información sin conocer la existencia directa del otro, acoplando bajo mediante un medio compartido (sistema de archivos). El cliente escribe mensajes de entrada y el servidor los lee, los procesa (convierte a mayúsculas) y escribe la respuesta en un archivo de salida.

## Códigos y archivos del ejercicio
```
APE2/
├── README.md                        # Este archivo
├── ape_guia 2 distribuidos-signed-signed-firmado.pdf  # Guía de la práctica
├── documentacion.odt                # Documentación original de la práctica
├── docker-compose.yml               # Orquestación con volumen compartido
├── Dockerfile.servidor              # Imagen del servidor
├── Dockerfile.cliente               # Imagen del cliente
├── entrada_servidor.txt             # Archivo de entrada (comunicación)
├── salida_servidor.txt              # Archivo de salida (respuesta)
├── Cliente/
│   └── cliente.py                   # Cliente interactivo (escribe en entrada_servidor.txt)
└── Servidor/
    └── servidor.py                  # Servidor daemon (lee entrada, procesa, escribe salida)
```

## Qué se necesita para replicar o ejecutar el ejercicio
- Docker y Docker Compose (recomendado)
- Opcional: Python 3.11+ para ejecución local sin Docker

### Comandos de replicación
Desde la carpeta `APE2`:

```bash
# Ejecución con Docker (recomendado)
docker compose up --build -d servidor
docker compose logs -f servidor

# En otra terminal:
docker compose run --rm cliente

# Dentro del cliente, escribir un mensaje (por ejemplo: hola mundo)
# El servidor responderá con el texto en mayúsculas (HOLA MUNDO)
# Escribir salir para terminar

# Ejecución local (sin Docker)
# Terminal 1: Servidor
python Servidor/servidor.py

# Terminal 2: Cliente
python Cliente/cliente.py
```

## Resultados obtenidos
- Cliente y servidor funcionan desacoplados mediante archivos compartidos (entrada_servidor.txt y salida_servidor.txt)
- El servidor convierte el mensaje recibido a mayúsculas y lo devuelve al cliente
- Ejemplo de interacción: cliente envía hola mundo, servidor responde HOLA MUNDO
- El contenedor del servidor permanece activo y el cliente se ejecuta de forma desechable
- El volumen compartido comunicacion permite el intercambio de archivos entre contenedores
- Dockerizado y funcional en local

## Preguntas de control
1. ¿Qué significa que cliente y servidor estén desacoplados?
2. ¿Qué ventajas tiene desarrollar componentes por separado?
3. ¿Qué problemas pueden surgir al integrar sistemas independientes?
4. ¿Qué sucede si el servidor no está ejecutándose?
5. ¿Cómo se simula la comunicación en esta práctica?
6. ¿Qué limitaciones tiene este modelo frente a uno real?
7. ¿Cómo se podría mejorar la sincronización?
8. ¿Qué pasaría si múltiples clientes usaran el sistema?

## Notas técnicas
- Polling: el servidor revisa el archivo de entrada cada 1 segundo
- Deduplicación: usa ultimo_mensaje para no reprocesar el mismo contenido
- Latencia simulada: el cliente espera 2 segundos antes de leer la respuesta
- Volumen compartido: comunicacion (Docker named volume) montado en /comunicacion permite el intercambio entre contenedores
- Cliente interactivo: requiere stdin_open y tty en docker-compose

## Declaración de uso de IA
Este README fue redactado y revisado con asistencia de herramientas de inteligencia artificial para la estructuración del contenido. El estudiante validó que toda la información presentada concuerda con el trabajo realizado y los documentos originales de la práctica.
