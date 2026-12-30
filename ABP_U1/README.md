# Sistemas Distribuidos - ABP U1
Plataforma de Reservas de Vuelos - Arquitectura de Microservicios

## Objetivo
Implementar una plataforma de reservas de vuelos basada en arquitectura de microservicios, demostrando comunicación entre servicios mediante RabbitMQ, persistencia de datos con PostgreSQL, patrón Saga para transacciones distribuidas, autenticación JWT, y comunicación en tiempo real vía WebSocket.

## Problema que resuelve
Una plataforma de reservas de vuelos requiere coordinar múltiples dominios (vuelos, reservas, pagos, usuarios, inventario de asientos, notificaciones) de forma desacoplada y escalable. Este trabajo muestra cómo descomponer un sistema monolítico en microservicios independientes que se comunican mediante eventos asíncronos, garantizando consistencia eventual mediante el patrón Saga y outbox, y exponiendo una API unificada a través de un gateway.

## Códigos y archivos del ejercicio
```
ABP_U1/
├── README.md                        # Este archivo
├── docker-compose.yml               # Orquestación completa: infra + 8 microservicios
├── CONSTITUCION.md                  # Constitución del equipo / reglas de trabajo
├── .env.example                     # Plantilla de variables de entorno
├── .gitignore
├── gateway/                         # API Gateway (Spring Cloud Gateway, puerto 8080)
│   ├── Dockerfile, pom.xml, application.yml
│   └── src/main/java/com/empresa/gateway/
├── websocket-server/                # WebSocket tiempo real (puerto 8090)
│   ├── Dockerfile, pom.xml
│   └── src/main/java/com/empresa/websocket/
├── frontend/                        # Interfaz web (React, puerto 3000)
│   ├── Dockerfile, package.json
│   └── src/
├── servicios/                       # 6 microservicios de negocio
│   ├── vuelos/                      # Catálogo de vuelos (puerto 8081)
│   ├── reservas/                    # Reservas y Saga (puerto 8082)
│   ├── pagos/                       # Procesamiento de pagos (puerto 8083)
│   ├── usuarios/                    # Auth, JWT y perfiles (puerto 8084)
│   ├── inventario-asientos/         # Disponibilidad de asientos (puerto 8085)
│   └── notificaciones/              # Emails y eventos (puerto 8086)
└── infra/                           # RabbitMQ, PostgreSQL, configuración
```

## Qué se necesita para replicar o ejecutar el ejercicio
- Docker y Docker Compose
- Java 17 y Maven (para compilación local sin Docker)
- Copiar `.env.example` a `.env` y configurar `JWT_SECRET`

### Comandos de replicación
Desde la carpeta `ABP_U1`:

```bash
# Copiar variables de entorno
cp .env.example .env
# Editar .env y configurar JWT_SECRET (requerido)

# Levantar toda la pila (infraestructura + microservicios + frontend)
docker compose --profile all up --build

# Verificar estado de los contenedores
docker compose ps

# RabbitMQ Management UI
# http://localhost:15672 (admin/admin123)

# Frontend
# http://localhost:3000

# API Gateway
# http://localhost:8080

# Detener todo
docker compose down
```

## Servicios y puertos
| Servicio | Puerto | Tecnología |
|----------|--------|------------|
| API Gateway | 8080 | Spring Cloud Gateway |
| Vuelos | 8081 | Java + Spring Boot |
| Reservas | 8082 | Java + Spring Boot |
| Pagos | 8083 | Java + Spring Boot |
| Usuarios | 8084 | Java + Spring Boot |
| Inventario de asientos | 8085 | Java + Spring Boot |
| Notificaciones | 8086 | Java + Spring Boot |
| WebSocket tiempo real | 8090 | Spring Boot WebSocket |
| Frontend | 3000 | React |
| RabbitMQ Management | 15672 | HTTP |

## Resultados obtenidos
- Arquitectura de 8 microservicios desacoplados comunicados por RabbitMQ
- Persistencia de datos con PostgreSQL (una base de datos por servicio)
- Patrón Saga con outbox para transacciones distribuidas entre reservas, pagos e inventario
- Autenticación y autorización con JWT en el servicio de usuarios y gateway
- Comunicación en tiempo real vía WebSocket para notificaciones al frontend
- Frontend en React consumiendo la API unificada a través del gateway
- Todo dockerizado y orquestable con un solo `docker compose up`

## Organización del equipo (4 integrantes)
- Integrante 1: `gateway/`, `usuarios/`, seguridad JWT
- Integrante 2: `vuelos/`, `inventario-asientos/`
- Integrante 3: `reservas/`, `pagos/` (Saga e idempotencia)
- Integrante 4: `notificaciones/`, `websocket-server/`, `frontend/`
Cada integrante trabaja en su propia rama y hace Pull Request a `main`.

## Declaración de uso de IA
Este README fue redactado y revisado con asistencia de herramientas de inteligencia artificial para la estructuración del contenido. El estudiante validó que toda la información presentada concuerda con el trabajo realizado y los documentos originales de la práctica.
