# APE 4 — Mecanismos de Comunicación IPC y Red

## Objetivo
Implementar un sistema de asignación de pedidos (tipo delivery) que integre comunicación entre procesos (IPC) usando colas, comunicación en red mediante sockets TCP, y un agente de decisión basado en IA (Ollama) para asignación de tareas según carga y distancia, evaluando su comportamiento frente a la carga y la distancia.

## Problema que resuelve
Asignar pedidos de delivery a trabajadores disponibles de forma distribuida, usando colas IPC para coordinar procesos locales y sockets TCP para enviar los pedidos a workers remotos, con un gateway que consulta a un agente IA para decidir el destino óptimo de cada pedido.

## Códigos y archivos del ejercicio
```
APE4/
├── README.md                        # Este archivo
├── ape_guia 4 distribuidos-signed-signed-firmado.pdf  # Guía de la práctica
├── Dockerfile                       # Imagen Python 3.11-slim con todo el código
├── docker-compose.yml               # Orquestación: sistema principal + 2 workers TCP
├── requirements.txt                 # Dependencias Python (requests)
└── ape/
    ├── cliente_system/
    │   ├── app.py                   # Orquestador principal: inicia IPC y transmite pedidos
    │   ├── cliente.py               # Cliente: lee memoria compartida y envía por TCP al gateway
    │   └── ipc_system/
    │       ├── controls/
    │       │   ├── productor.py     # Genera pedidos simulados en cola IPC
    │       │   ├── procesador.py    # Valida pedidos y los envía a cola procesada
    │       │   └── main.py          # Punto de entrada IPC
    │       └── (otros archivos de apoyo)
    ├── gateway/
    │   ├── conexionAPI.py           # Cliente HTTP a API externa de IA
    │   └── pruebaConexionAPI.py     # Prueba de conexión a la API
    ├── gateway-system/
    │   ├── agente_ia.py             # Agente de decisión: consulta Ollama y selecciona worker
    │   ├── gateway.py               # Gateway TCP: recibe pedidos, decide worker, envía por socket
    │   └── test_qwen.py             # Prueba de conexión al modelo de IA
    └── servidores-system/
        └── worker.py                # Servidor TCP: escucha pedidos en puerto 7001 o 7002
```

## Qué se necesita para replicar o ejecutar el ejercicio
- Docker y Docker Compose (recomendado)
- Opcional: Python 3.11+ y Ollama instalado localmente para usar el agente de decisión real
- Si no hay Ollama disponible, el sistema aplica una regla de respaldo (menor carga)

### Comandos de replicación
Desde la carpeta `APE4`:

```bash
# Construir y levantar todo el sistema (sistema + 2 workers TCP)
docker compose up --build -d

# Verificar que los contenedores estén activos
docker compose ps

# Ver logs del sistema principal
docker compose logs -f sistema

# Ver logs del worker 1
docker compose logs -f worker-7001

# Ver logs del worker 2
docker compose logs -f worker-7002

# Detener el sistema
docker compose down
```

El sistema principal ejecuta app.py, que inicia los procesos IPC (productor y procesador), transmite los pedidos procesados al gateway, y el gateway los enruta por sockets TCP a los workers escuchando en los puertos 7001 y 7002.

## Resultados obtenidos
- Generación de pedidos simulados con ID, distancia, prioridad y cantidad de ítems
- Procesamiento de pedidos mediante cola IPC (multiprocessing.Queue)
- Envío de pedidos por sockets TCP desde el cliente al gateway
- Decisión de asignación de worker mediante agente IA con fallback a regla de menor carga
- Recepción y procesamiento de pedidos en workers TCP (puertos 7001 y 7002)
- Confirmación de entrega (status COMPLETADO) enviada de vuelta al gateway

## Puertos utilizados
- Gateway: 6000 (TCP, escucha clientes)
- Worker 1: 7001 (TCP)
- Worker 2: 7002 (TCP)
- Ollama API: 11434 (HTTP, opcional)

## Preguntas de control
1. Diferencia entre comunicación IPC (cola entre procesos) y sockets TCP
2. ¿Por qué el agente IA y el generador pueden ejecutarse en computadoras distintas sin compartir memoria?
3. ¿Qué información debe viajar en el mensaje para que el agente decida correctamente y qué pasa si falta la carga del nodo?
4. ¿Qué ocurre si un worker se desconecta mientras hay pedidos en la cola?

## Declaración de uso de IA
Este README fue redactado y revisado con asistencia de herramientas de inteligencia artificial para la estructuración del contenido. El estudiante validó que toda la información presentada concuerda con el trabajo realizado y los documentos originales de la práctica.
