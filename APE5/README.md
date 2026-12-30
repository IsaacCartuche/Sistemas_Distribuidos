# APE 5 — Mensajería Distribuida con RabbitMQ y MQTT

## Objetivo
Implementar la capa IoT de un sistema de monitoreo de flota logística utilizando MQTT (Mosquitto broker) para sensores vehiculares, SQLite para almacenamiento de telemetría con alertas automáticas, y RabbitMQ (AMQP) para procesamiento de alertas vía servicio puente, aplicando patrones de publicación/suscripción y competing consumers.

## Problema que resuelve
Monitorear una flota de vehículos en tiempo real mediante sensores IoT que publican telemetría en topics jerárquicos MQTT, almacenar los datos en una base de datos SQLite, generar alertas automáticas por umbrales de temperatura y combustible, y reenviar esas alertas a colas de RabbitMQ para su consumo por microservicios posteriores.

## Códigos y archivos del ejercicio
```
APE5/
├── README.md                        # Este archivo
├── APE_5_Isaac_Cartuche.pdf         # Guía de la práctica
├── docker-compose.yml               # Mosquitto + RabbitMQ
├── requirements.txt                 # paho-mqtt, pika
├── mosquitto/
│   ├── config/mosquitto.conf        # listener 1883, persistence
│   └── data/                        # mosquitto.db (persistido)
├── sensor_simulador.py              # Publicador: 3 vehículos × 3 sensores (QoS 1)
├── simulador_sensores.py            # Versión alternativa (9 mensajes por ronda)
├── suscriptor_almacenamiento.py     # Suscriptor básico (alertas en consola)
├── suscriptor_sqlite.py             # Suscriptor completo: SQLite + alertas + índices
└── mqtt_rabbitmq_bridge.py          # Puente: MQTT → RabbitMQ (filtra alertas)
```

## Qué se necesita para replicar o ejecutar el ejercicio
- Docker y Docker Compose
- Python 3.10+ con paho-mqtt y pika (para ejecución local sin Docker)

### Comandos de replicación
Desde la carpeta `APE5`:

```bash
# 1. Levantar brokers (Mosquitto y RabbitMQ)
docker compose up -d

# 2. Verificar que los contenedores estén activos
docker compose ps

# 3. Ejecutar simulador de sensores (Terminal 1)
python sensor_simulador.py

# 4. Ejecutar suscriptor con almacenamiento (Terminal 2)
python suscriptor_sqlite.py

# 5. Ejecutar puente MQTT-RabbitMQ (Terminal 3)
python mqtt_rabbitmq_bridge.py

# 6. Detener todo
docker compose down
```

RabbitMQ Management UI: http://localhost:15672 (guest/guest)

## Resultados obtenidos
- Broker Mosquitto en Docker recibiendo y distribuyendo mensajes MQTT
- Simulador de 3 vehículos publicando GPS, temperatura y combustible en topics jerárquicos flota/{id}/{sensor} con QoS 1
- Suscriptor SQLite almacenando telemetría en 3 tablas con alertas automáticas (temperatura > 4°C, combustible < 20%)
- Puente MQTT a RabbitMQ filtrando alertas hacia 3 colas durables (cola.gps.telemetria, cola.alertas.temperatura, cola.combustible.nivel)

## Verificación de colas RabbitMQ
Desde la carpeta `APE5`:
```bash
python -c "
import pika
cred = pika.PlainCredentials('guest','guest')
conn = pika.BlockingConnection(pika.ConnectionParameters(host='localhost', credentials=cred))
ch = conn.channel()
for q in ['cola.gps.telemetria','cola.alertas.temperatura','cola.combustible.nivel']:
    m = ch.queue_declare(queue=q, passive=True)
    print(f'{q}: {m.method.message_count} msgs')
conn.close()
"
```

## Preguntas de control
1. Diferencias entre MQTT y AMQP
2. Topics de MQTT vs exchanges y colas de RabbitMQ
3. Niveles de QoS en MQTT y su uso apropiado

## Declaración de uso de IA
Este README fue redactado y revisado con asistencia de herramientas de inteligencia artificial para la estructuración del contenido. El estudiante validó que toda la información presentada concuerda con el trabajo realizado y los documentos originales de la práctica.
