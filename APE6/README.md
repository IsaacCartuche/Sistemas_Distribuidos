# APE 6 — Sistema Integral de Monitoreo de Flota (IoT + Microservicios)

## Objetivo
Sistema completo de monitoreo de flota logística integrando una capa IoT con Python y MQTT, y una capa de microservicios con Spring Boot y AMQP, exponiendo una API REST para consultar el estado de la flota y consumiendo alertas de RabbitMQ.

## Problema que resuelve
Unificar la telemetría de sensores IoT (GPS, temperatura, combustible) con el procesamiento de alertas mediante microservicios Spring Boot, permitiendo consultar el estado de la flota a través de una API REST y notificar eventos críticos vía RabbitMQ.

## Códigos y archivos del ejercicio
```
APE6/
├── README.md                        # Este archivo
├── APE_6_Isaac_Cartuche.pdf         # Guía de la práctica
├── docker-compose.yml               # Orquestación completa (host network)
├── infra/
│   ├── docker-compose.yml           # Solo infra: Mosquitto + RabbitMQ
│   └── mosquitto/
│       ├── config/mosquitto.conf    # listener 1883, persistence
│       └── data/                    # mosquitto.db persistido
└── services/
    ├── python/                      # Capa IoT (Python)
    │   ├── bridge.py                # Puente MQTT → RabbitMQ (4 colas)
    │   ├── simulador_sensores.py    # 3 vehículos × 3 sensores, QoS 1
    │   ├── suscriptor_almacenamiento.py  # SQLite + alertas
    │   ├── requirements.txt         # paho-mqtt, pika
    │   ├── Dockerfile.bridge
    │   └── Dockerfile.simulador
    └── spring-boot/
        └── fleet-monitor/           # Microservicio Spring Boot
            ├── Dockerfile           # Multi-stage Maven + JRE
            ├── pom.xml              # Spring Boot 3.1.5, AMQP, JPA, H2, Web
            └── src/main/java/com/fleet/monitor/
                ├── config/RabbitMQConfig.java    # DirectExchange + 4 colas + bindings
                ├── consumer/GpsConsumer.java     # @RabbitListener(cola.gps.telemetria) → H2
                ├── consumer/AlertConsumer.java   # @RabbitListener(alertas) → notificaciones
                ├── model/GpsMessage.java         # DTO JSON
                ├── model/GpsEntity.java          # JPA Entity → H2 table gps_data
                ├── repository/GpsRepository.java # JPA + custom queries
                └── controller/FleetController.java  # REST /api/fleet/status, /vehicle/{id}/telemetria
```

## Qué se necesita para replicar o ejecutar el ejercicio
- Docker y Docker Compose
- Java 17 y Maven (para construir la imagen del microservicio Spring Boot)

### Comandos de replicación
Desde la carpeta `APE6`:

```bash
# Levantar toda la pila (infraestructura + servicios)
docker compose up --build -d

# Verificar estado de los contenedores
docker compose ps

# Ver logs del simulador de sensores
docker compose logs -f simulador_sensores

# Ver logs del puente MQTT-RabbitMQ
docker compose logs -f bridge

# Ver logs del microservicio Fleet Monitor
docker compose logs -f fleet-monitor

# RabbitMQ Management UI
# http://localhost:15672  (admin / admin123)

# Detener todo
docker compose down
```

## Resultados obtenidos
- Mosquitto y RabbitMQ ejecutándose en Docker con red host para comunicación entre contenedores
- Simulador de 3 vehículos publicando 9 mensajes por ronda (GPS, temperatura, combustible) con QoS 1
- Suscriptor SQLite almacenando telemetría con alertas automáticas
- Puente MQTT a RabbitMQ enrutando a 4 colas (telemetría GPS, alertas temperatura, alertas combustible, notificaciones)
- Microservicio Spring Boot Fleet Monitor consumiendo colas de RabbitMQ y persistiendo en H2/JPA
- API REST expuesta en el puerto 8080 con endpoints /api/fleet/status y /vehicle/{id}/telemetria

## Endpoints REST disponibles
- GET http://localhost:8080/api/fleet/status — estado general de la flota
- GET http://localhost:8080/api/fleet/vehicle/{id}/telemetria — telemetría de un vehículo

## Colas RabbitMQ
- cola.gps.telemetria: todos los mensajes GPS → GpsConsumer → H2
- cola.alertas.temperatura: alertas de temperatura > 4°C → AlertConsumer
- cola.combustible.nivel: alertas de combustible < 20% → AlertConsumer
- cola.notificaciones: reenvío de notificaciones → futuro consumidor

## Declaración de uso de IA
Este README fue redactado y revisado con asistencia de herramientas de inteligencia artificial para la estructuración del contenido. El estudiante validó que toda la información presentada concuerda con el trabajo realizado y los documentos originales de la práctica.
