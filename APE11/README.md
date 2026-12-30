# APE 11 - Tolerancia a Fallas Bizantinas (BFT)

**Asignatura:** Sistemas Distribuidos  
**Ciclo:** 6to  
**Unidad:** Dos  
**Práctica:** 11  
**Fecha:** 08 de diciembre de 2026  
**Estudiante:** Isaac Cartuche  
**Docente:** José O. Guamán Q.  
**Carrera:** Computación - FEIRNNR

## Objetivo
Implementar una capa de consenso tolerante a fallas bizantinas (BFT) sobre una plataforma de microservicios existente, integrando el algoritmo Bully para elección de líder, votación simple, detección de nodos bizantinos y evaluación de tolerancia a fallos bajo la condición N ≥ 3f + 1.

## Problema que resuelve
En sistemas distribuidos, un nodo puede fallar de forma arbitraria (falla bizantina), enviando información contradictoria a distintos nodos y rompiendo el consenso. Este trabajo demuestra cómo un grupo de nodos puede llegar a acuerdo nonostante la presencia de nodos bizantinos, utilizando el algoritmo Bully para elegir un coordinador y votación replicada vía RabbitMQ para tomar decisiones conjuntas.

## Códigos y archivos del ejercicio
```
APE11/
├── README.md                        # Este archivo
├── APE_11_Isaac_Cartuche.pdf        # Guía de la práctica
├── docker-compose.yml               # Orquestación: infra + 8 microservicios + consenso BFT
├── CONSTITUCION.md                  # Constitución del equipo / reglas de trabajo
├── ENTREGA_FINAL.md                 # Resumen de la entrega final
├── test_ape11_completo.sh           # Script automatizado de prueba de las 4 partes
├── test_parte1_bully.sh             # Script de prueba solo Parte 1 (Bully)
├── .env.example                     # Plantilla de variables de entorno
├── .gitignore
├── consensus-core/                  # Módulo consenso BFT (Spring Boot + Java 17)
│   ├── Dockerfile
│   ├── pom.xml
│   ├── application.yml
│   └── src/main/java/com/empresa/consensus/
│       ├── bully/                   # Algoritmo Bully adaptado a RabbitMQ
│       │   ├── NodoConsenso.java
│       │   └── BullyMessageListener.java
│       ├── voting/                  # Votación distribuida
│       │   ├── CoordinadorVotacion.java
│       │   └── ParticipanteVotacion.java
│       ├── byzantine/               # Nodos con fallas bizantinas
│       │   └── NodoBizantino.java
│       ├── metrics/                 # Métricas de consenso (historial de rondas)
│       │   └── MetricasConsenso.java
│       ├── config/                  # Configuración RabbitMQ y propiedades
│       │   ├── ConsensusProperties.java
│       │   └── RabbitMQConfig.java
│       ├── controller/              # REST endpoints del consenso
│       │   └── ConsensusController.java
│       ├── model/                   # Modelos de datos
│       │   ├── Mensaje.java, TipoMensaje.java, Voto.java, Resultado.java
│       └── ConsensusApplication.java
├── servicios/                       # ABP_U1: 8 microservicios (vuelos, reservas, pagos, usuarios, inventario-asientos, notificaciones, gateway, websocket-server)
├── gateway/                         # API Gateway (Spring Cloud Gateway)
├── websocket-server/                # WebSocket tiempo real
├── frontend/                        # Interfaz web (React)
├── infra/                           # RabbitMQ, PostgreSQL, Prometheus, Grafana
├── docs/
├── PARTE1_EVIDENCIA.md              # Evidencia Parte 1: Elección de líder (Bully)
├── PARTE2_EVIDENCIA.md              # Evidencia Parte 2: Votación simple
├── PARTE3_EVIDENCIA.md              # Evidencia Parte 3: Nodos bizantinos
└── PARTE4_EVIDENCIA.md              # Evidencia Parte 4: Evaluación N≥3f+1
```

## Qué se necesita para replicar o ejecutar el ejercicio
- Docker y Docker Compose
- Java 17 y Maven (para compilación local sin Docker)
- Variables de entorno en `.env` (copiar de `.env.example`)

### Comandos de replicación
Desde la carpeta `APE11`:

```bash
# Copiar variables de entorno
cp .env.example .env

# Levantar toda la pila (infraestructura + microservicios + consenso BFT)
docker compose --profile all up --build

# Verificar estado de los contenedores
docker compose ps

# Ver logs del servicio de consenso
docker compose logs -f servicio-consenso

# RabbitMQ Management UI
# http://localhost:15672 (admin/admin123)

# Frontend
# http://localhost:3000

# API Gateway
# http://localhost:8080

# Detener todo
docker compose down
```

## Resultados obtenidos
- **Parte 1:** Elección de líder mediante algoritmo Bully — coordinador P7 elegido, estado consistente en los 7 nodos
- **Parte 2:** Votación simple — transacción tx-001 aprobada mediante mayoría simple, decisión difundida a todos los nodos
- **Parte 3:** Fallas bizantinas — 2 nodos bizantinos (P3, P6) con votos contradictorios, consenso alcanzado con mayoría honesta (5 de 7)
- **Parte 4:** Evaluación de tolerancia — con N=7, máximo f=2 bizantinos tolerables (condición N ≥ 3f+1 cumplida); con f=3 el consenso no se garantiza

## Endpoints REST del consenso (servicio en puerto 8087-8093)
| Endpoint | Método | Descripción |
|----------|--------|-------------|
| `/consensus/leader` | GET | Líder actual, isLeader, nodeId |
| `/consensus/status` | GET | Estado completo (elección, activo) |
| `/consensus/election/trigger` | POST | Forzar nueva elección |
| `/consensus/fail` / `/recover` | POST | Simular fallo/recuperación |
| `/consensus/vote/start` | POST | Iniciar votación (solo coordinador) |
| `/consensus/vote/status/{txId}` | GET | Estado de votación activa |
| `/consensus/byzantine/enable` | POST | Activar modo bizantino |
| `/consensus/byzantine/disable` | POST | Desactivar modo bizantino |
| `/consensus/byzantine/strategy` | POST | Definir votos por destinatario |
| `/consensus/metrics/history` | GET | Historial completo de experimentos |

## Puertos utilizados
| Servicio | Puerto | Protocolo |
|----------|--------|-----------|
| Consenso P1-P7 | 8087-8093 | HTTP + RabbitMQ |
| RabbitMQ AMQP | 5672 | AMQP |
| RabbitMQ Management | 15672 | HTTP |
| ABP_U1 Gateway | 8080 | HTTP |
| ABP_U1 Servicios | 8081-8086 | HTTP |
| ABP_U1 WebSocket | 8090 | WS |
| ABP_U1 Frontend | 3000 | HTTP |

## Preguntas de control
1. ¿Qué es una falla bizantina? Nodo que se comporta arbitrariamente, enviando información contradictoria a distintos nodos.
2. ¿Por qué son más complejas que fallas por caída? La falla por caída es silenciosa (no responde); la bizantina es activa y engañosa (responde mal intencionadamente).
3. ¿Qué representa N ≥ 3f + 1? El mínimo de nodos totales para tolerar f bizantinos y garantizar consenso.
4. ¿Cuántos nodos bizantinos tolera un sistema de 7 nodos? f = 2 (7 ≥ 3×2+1 = 7). Con 3 bizantinos (7 ≥ 10 ✗) no se garantiza.

## Declaración de uso de IA
Este README fue redactado y revisado con asistencia de herramientas de inteligencia artificial para la estructuración del contenido. El estudiante validó que toda la información presentada concuerda con el trabajo realizado y los documentos originales de la práctica.
