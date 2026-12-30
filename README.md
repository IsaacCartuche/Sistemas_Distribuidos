# Sistemas Distribuidos — Repositorio de Prácticas (APE 1-11 + ABP U1)

## Materia
Sistemas Distribuidos — 6to Ciclo — Carrera de Computación — FEIRNNR / Universidad Nacional de Loja

## Propósito del repositorio
Contiene las Actividades Práctico-Experimentales (APE) del curso de Sistemas Distribuidos, cada una implementando conceptos fundamentales de sistemas distribuidos con código funcional y, cuando aplica, dockerizado para ejecución local. Incluye también el ABP de Unidad 1 (plataforma de reservas de vuelos). Repositorio presentado como portafolio académico.

## Contenido por APE / ABP

| Trabajo | Tema | Tecnologías principales | Estado |
|---------|------|------------------------|--------|
| **APE 1** | Análisis colaborativo de arquitecturas (Cliente-Servidor, P2P, Multicapa, Microservicios) | Documentación, Diagramas draw.io | Documentación completa |
| **APE 2** | Arquitectura Cliente-Servidor con comunicación por archivos | Python, Docker, docker-compose | Dockerizado, funcional |
| **APE 3** | Sincronización: Exclusión mutua, Semáforos, Productor-Consumidor, Puente, Impresión | Spring Boot (5 ejercicios), Maven, Docker | 5 ejercicios dockerizados |
| **APE 4** | IPC + Sockets TCP + IA (Ollama) — Sistema de asignación de pedidos | Python, multiprocessing, socket, Ollama | Dockerizado, funcional |
| **APE 5** | Capa IoT: MQTT (Mosquitto) + RabbitMQ — Sensores, SQLite, Puente | Python (paho-mqtt, pika), Mosquitto, RabbitMQ, SQLite | Dockerizado, funcional |
| **APE 6** | Sistema integral IoT + Microservicios Spring Boot | Spring Boot (AMQP, JPA, H2, Web), Python, Mosquitto, RabbitMQ | Dockerizado, funcional |
| **APE 7** | Análisis comparativo de algoritmos de sincronización | Documentación teórica (PDF) | Documentación completa |
| **APE 9** | Implementación de algoritmos de exclusión mutua distribuida | Python, multiprocessing, Docker | Dockerizado, funcional |
| **APE 10** | Algoritmo de Elección de Coordinador (Bully Algorithm) | Java, Docker | Dockerizado, funcional |
| **APE 11** | Tolerancia a Fallas Bizantinas (BFT) — Consenso sobre ABP U1 | Java 17, Spring Boot, RabbitMQ, Docker | Dockerizado, funcional |
| **ABP U1** | Plataforma de Reservas de Vuelos — Arquitectura de Microservicios | Java 17, Spring Boot, RabbitMQ, PostgreSQL, Docker, React | Dockerizado, funcional |

## Estructura general

```
Sistemas_Distribuidos/
├── APE 1/              # Documentación y diagramas de arquitecturas
├── APE2/               # Cliente-Servidor archivos (Python + Docker)
├── APE3/               # 5 ejercicios sincronización (Spring Boot + Docker)
├── APE4/               # IPC + TCP + IA (Python + Docker)
├── APE5/               # MQTT + RabbitMQ (Python + Docker)
├── APE6/               # IoT + Microservicios (Spring Boot + Python + Docker)
├── APE7/               # Reporte teórico de sincronización (PDF)
├── APE 9/              # Algoritmos de exclusión mutua distribuida (Python + Docker)
├── APE10/              # Algoritmo Bully de elección de coordinador (Java + Docker)
├── APE11/              # Consenso BFT sobre ABP U1 (Java + Docker)
├── ABP_U1/             # Plataforma de Reservas de Vuelos (Java + Docker)
└── Clase_Invertida_Sockets_Ejercicio/  # Ejercicio de clase invertida sobre sockets
```

## Requisitos globales

- Docker + Docker Compose
- Python 3.10+ (para APE 2, 4, 5, 6, 9)
- Java 17 y Maven (para APE 3, 6, 10, 11, ABP U1)
- Ollama instalado localmente (opcional, para APE 4 con agente de IA real)

## Ejecución rápida

Cada trabajo tiene su propio `docker-compose.yml` independiente (excepto APE 1 y APE 7 que son documentación). Desde la carpeta de cada trabajo:

```bash
# APE 2
cd APE2
docker compose up --build -d servidor
docker compose run --rm cliente

# APE 3 (cada ejercicio por separado)
cd APE3/EJERCICIO1 && docker compose up --build
cd APE3/ejercicio2 && docker compose up --build
cd APE3/EJERCICIO3 && docker compose up --build
cd APE3/Ejercicio4 && docker compose up --build
cd APE3/ejercicio5 && docker compose up --build

# APE 4
cd APE4
docker compose up --build -d

# APE 5
cd APE5
docker compose up -d
python sensor_simulador.py      # Terminal 1
python suscriptor_sqlite.py     # Terminal 2
python mqtt_rabbitmq_bridge.py  # Terminal 3

# APE 6
cd APE6
docker compose up --build -d
# REST API: http://localhost:8080/api/fleet/status
# RabbitMQ UI: http://localhost:15672 (admin/admin123)

# APE 9
cd "APE 9"
docker compose build
docker compose run --rm centralizado
docker compose run --rm ricart-agrawala
docker compose run --rm anillo

# APE 10
cd APE10
docker compose up --build

# APE 11
cd APE11
cp .env.example .env
docker compose --profile all up --build

# ABP U1
cd ABP_U1
cp .env.example .env
docker compose --profile all up --build
```

## Puertos por trabajo (evitan conflictos)

| Trabajo | Mosquitto | RabbitMQ AMQP | RabbitMQ UI | Otros |
|---------|-----------|---------------|-------------|-------|
| APE 5 | 1883 | 5672 | 15672 | — |
| APE 6 | 1883 | 5672 | 15672 | Fleet Monitor 8080 |
| APE 4 | — | — | — | Workers TCP 7001, 7002; Gateway 6000 |
| APE 11 / ABP U1 | — | 5672 | 15672 | Gateway 8080, Servicios 8081-8086, WebSocket 8090, Frontend 3000, Consenso 8087-8093 |

## Documentación individual

Cada carpeta de trabajo contiene su propio `README.md` con:
- Qué trata el ejercicio y qué problema resuelve
- Códigos y archivos incluidos
- Qué se necesita para replicar o ejecutar
- Comandos de replicación desde la carpeta del trabajo (cuando aplica)
- Resultados obtenidos
- Declaración de uso de IA

## Clase Invertida — Sockets

Directorio `Clase_Invertida_Sockets_Ejercicio/` con material de presentación sobre sockets (ver subcarpeta `presentacion_sockets/`).

## Declaración de uso de IA
Este README del repositorio fue redactado y revisado con asistencia de herramientas de inteligencia artificial para la estructuración del contenido. El estudiante validó que toda la información presentada concuerda con el estado actual del repositorio y los documentos originales de cada práctica.
