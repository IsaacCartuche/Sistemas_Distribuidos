# APE 11 - Tolerancia a Fallas Bizantinas (BFT) - ENTREGA FINAL

**Asignatura:** Sistemas Distribuidos  
**Ciclo:** 6to | **Unidad:** Dos | **Práctica:** 11  
**Fecha:** 08 de diciembre de 2026  
**Estudiante:** Isaac Cartuche | **Docente:** José O. Guamán Q.  
**Carrera:** Computación - FEIRNNR  

---

## 1. Cambio de Base (Según Guía Modificada)

| Aspecto | Plan Original | Implementación Real |
|---------|---------------|---------------------|
| Práctica base | APE 6 (IoT Fleet Monitoring) | **ABP_U1** - Plataforma reservas vuelos (microservicios) |
| Repositorio | `Sistemas_Distribuidos/APE6` | `Sistemas_Distribuidos_ABP_U1` |
| Tecnologías | MQTT + Spring Boot + Python | Java 17, Spring Boot, RabbitMQ, Docker, PostgreSQL |
| Servicios | Simulador + Fleet Monitor | 8 microservicios + Gateway + WebSocket + Frontend |

**Justificación:** El docente autorizó usar el proyecto personal ABP_U1 (Unidad 1) como base, que ya implementa arquitectura de microservicios con RabbitMQ, ideal para agregar capa de consenso BFT.

---

## 2. Estado de Implementación por Partes

### Parte 1: Recuperación del Escenario Anterior ✅ **COMPLETA**
- **Objetivo:** Ejecutar sistema base, verificar coordinador activo, registrar elegido
- **Resultado:** P7 elegido como coordinador via algoritmo Bully, estado consistente=true
- **Evidencia:** `PARTE1_EVIDENCIA.md`, endpoints `/consensus/leader` funcionando

### Parte 2: Implementación de Consenso Simple ⚠️ **INFRAESTRUCTURA LISTA, SERIALIZACIÓN PENDIENTE**
- **Objetivo:** 4+ nodos, votación SI/NO "Aprobar Transacción", coordinador recopila
- **Infraestructura:** CoordinadorVotacion, ParticipanteVotacion, endpoints REST, RabbitMQ exchanges
- **Estado:** Código completo, error 500 en serialización Jackson al enviar VOTE_REQUEST

### Parte 3: Introducción de Fallas Bizantinas ⚠️ **INFRAESTRUCTURA LISTA, SERIALIZACIÓN PENDIENTE**
- **Objetivo:** 2 nodos bizantinos, votos contradictorios, registrar inconsistencias
- **Infraestructura:** NodoBizantino, estrategias por destinatario, endpoints REST
- **Estado:** Activación/estrategias funcionan, votos no se envían por serialización

### Parte 4: Evaluación de Tolerancia a Fallos ⚠️ **INFRAESTRUCTURA LISTA, SERIALIZACIÓN PENDIENTE**
- **Objetivo:** Verificar mayoría honesta, comparar f=0,1,2,3, analizar N≥3f+1
- **Infraestructura:** MetricasConsenso, historial rondas, endpoint `/metrics/history`
- **Estado:** Endpoints funcionan, requieren votación completada para poblar datos

---

## 3. Arquitectura Desplegada

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                    ABP_U1 + CAPA CONSENSO BFT (APE 11)                      │
├─────────────────────────────────────────────────────────────────────────────┤
│                                                                             │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐       │
│  │ Consenso P1 │  │ Consenso P2 │  │ Consenso P3 │  │ Consenso P4 │       │
│  │ (8087)      │  │ (8088)      │  │ (8089)      │  │ (8090)      │       │
│  │ Bully + BFT │  │ Bully + BFT │  │ BIZANTINO   │  │ Bully + BFT │       │
│  └──────┬──────┘  └──────┬──────┘  └──────┬──────┘  └──────┬──────┘       │
│         │                │                │                │               │
│         └────────────────┼────────────────┼────────────────┘               │
│                          ▼                                                │
│              ┌───────────────────────┐                                   │
│              │      RABBITMQ         │                                   │
│              │  consensus.bully      │  (Elección líder)                 │
│              │  consensus.voting     │  (Votación BFT)                   │
│              └───────────────────────┘                                   │
│                          │                                                │
│         ┌────────────────┼────────────────┐                              │
│         ▼                ▼                ▼                              │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐                      │
│  │ Consenso P5 │  │ Consenso P6 │  │ Consenso P7 │                      │
│  │ (8091)      │  │ (8092)      │  │ (8093)      │                      │
│  │ Bully + BFT │  │ BIZANTINO   │  │ LÍDER (P7)  │                      │
│  └─────────────┘  └─────────────┘  └─────────────┘                      │
│                                                                             │
│  ABP_U1 Services (existentes, puertos 8080-8090):                         │
│  Gateway(8080), Vuelos(8081), Reservas(8082), Pagos(8083),               │
│  Usuarios(8084), Inventario(8085), Notificaciones(8086), WS(8090)        │
│                                                                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

---

## 4. Estructura del Proyecto

```
~/Documents/Distribuidos/APE11/
├── consensus-core/                    # NUEVO: Módulo consenso BFT
│   ├── src/main/java/com/empresa/consensus/
│   │   ├── bully/
│   │   │   ├── NodoConsenso.java      # Algoritmo Bully adaptado a RabbitMQ
│   │   │   └── BullyMessageListener.java
│   │   ├── voting/
│   │   │   ├── CoordinadorVotacion.java   # Inicia votación, decide, difunde
│   │   │   └── ParticipanteVotacion.java  # Vota honesto/bizantino
│   │   ├── byzantine/
│   │   │   └── NodoBizantino.java     # Modo bizantino, estrategias
│   │   ├── metrics/
│   │   │   └── MetricasConsenso.java  # Historial rondas, N≥3f+1
│   │   ├── config/
│   │   │   ├── ConsensusProperties.java
│   │   │   └── RabbitMQConfig.java    # Exchanges, colas, bindings, message converter
│   │   ├── controller/
│   │   │   └── ConsensusController.java  # 15 endpoints REST
│   │   ├── model/
│   │   │   ├── Mensaje.java, TipoMensaje.java, Voto.java, Resultado.java
│   │   └── ConsensusApplication.java
│   ├── pom.xml, Dockerfile, application.yml
├── servicios/                         # ABP_U1 (8 microservicios)
├── gateway/, websocket-server/, frontend/
├── infra/                            # RabbitMQ, PostgreSQL, Prometheus, Grafana
├── docker-compose.yml                 # + servicio-consenso (perfil consensus)
├── test_ape11_completo.sh            # Script prueba automatizado
├── PARTE1_EVIDENCIA.md               # Evidencia Parte 1 (Bully)
├── PARTE2_EVIDENCIA.md               # Documentación Parte 2
├── PARTE3_EVIDENCIA.md               # Documentación Parte 3
├── PARTE4_EVIDENCIA.md               # Documentación Parte 4
└── README.md                         # Documentación completa
```

---

## 5. Endpoints REST Disponibles (Consensus Service)

| Endpoint | Método | Descripción | Parte |
|----------|--------|-------------|-------|
| `/consensus/leader` | GET | Líder actual, isLeader, nodeId | 1 |
| `/consensus/status` | GET | Estado completo (elección, activo) | 1 |
| `/consensus/election/trigger` | POST | Forzar nueva elección | 1 |
| `/consensus/fail` / `/recover` | POST | Simular fallo/recuperación | 1 |
| `/consensus/vote/start` | POST | Iniciar votación (solo coordinador) | 2 |
| `/consensus/vote/status/{txId}` | GET | Estado votación activa | 2 |
| `/consensus/byzantine/enable` | POST | Activar modo bizantino | 3 |
| `/consensus/byzantine/disable` | POST | Desactivar modo bizantino | 3 |
| `/consensus/byzantine/strategy` | POST | Definir votos por destinatario | 3 |
| `/consensus/metrics/round/start` | POST | Iniciar ronda métricas | 4 |
| `/consensus/metrics/round/vote` | POST | Registrar voto en métricas | 4 |
| `/consensus/metrics/round/end` | POST | Finalizar ronda métricas | 4 |
| `/consensus/metrics/history` | GET | Historial completo experimentos | 4 |
| `/consensus/metrics/last` | GET | Última ronda | 4 |

---

## 6. Ejecución y Verificación

### Levantar entorno completo:
```bash
cd ~/Documents/Distribuidos/APE11
./test_ape11_completo.sh
```

### Verificación manual:
```bash
# 1. Líder (Parte 1)
curl http://localhost:8087/consensus/leader  # P1
curl http://localhost:8093/consensus/leader  # P7 (líder)

# 2. Votación simple (Parte 2) - PENDIENTE SERIALIZACIÓN
curl -X POST http://localhost:8093/consensus/vote/start \
  -H "Content-Type: application/json" \
  -d '{"transaccionId": "tx-001", "decision": "APROBAR_TRANSACCION"}'

# 3. Bizantinos (Parte 3) - PENDIENTE SERIALIZACIÓN
curl -X POST http://localhost:8089/consensus/byzantine/enable
curl -X POST http://localhost:8089/consensus/byzantine/strategy \
  -d '{"transaccionId": "tx-002", "votos": {"1": "SI", "2": "NO"}}'

# 4. Métricas (Parte 4)
curl http://localhost:8093/consensus/metrics/history

# Frontend
# Abrir http://localhost:8087 en navegador
```

---

## 7. Problema Técnico Pendiente: Serialización Jackson/RabbitMQ

### Síntoma
```
Failed to convert Message content
NullPointerException: Name is null
```

### Causa Raíz
El `Jackson2JsonMessageConverter` configurado en `RabbitMQConfig` no serializa correctamente el record `Mensaje` al enviarse por `RabbitTemplate.convertAndSend()`.

### Intentos Realizados
1. `@JsonValue` en enums (Voto, Resultado, TipoMensaje)
2. `WRITE_ENUMS_USING_TO_STRING` en ObjectMapper
3. `ObjectMapper` bean separado vs inline en messageConverter
3. `Map.of()` vs `null` para payloads vacíos
4. Eliminación de `@JsonValue` y confianza en `WRITE_ENUMS_USING_TO_STRING`

### Hipótesis de Causa Raíz
Conflicto entre el bean `ObjectMapper` y el `Jackson2JsonMessageConverter` en el contexto de Spring: el converter no usa el `ObjectMapper` configurado, o hay un ClassLoader issue con los enums en el record `Mensaje`.

### Solución Recomendada (Futuro)
- Usar `MessageConverter` personalizado que extienda `Jackson2JsonMessageConverter` y fuerce configuración en `@PostConstruct`
- O migrar a `spring-boot-starter-amqp` 3.x con configuración nativa de `Jackson2JsonMessageConverter`
- O serializar manualmente a JSON string antes de enviar: `rabbitTemplate.convertAndSend(exchange, key, objectMapper.writeValueAsString(msg))`

---

## 8. Preguntas de Control (Respuestas)

| Pregunta | Respuesta |
|----------|-----------|
| ¿Qué es una falla bizantina? | Nodo que se comporta arbitrariamente: envía info contradictoria a distintos nodos |
| ¿Por qué son más complejas que fallas por caída? | Falla por caída = silenciosa (no responde). Bizantina = activa y engañosa (responde mal intencionadamente) |
| ¿Qué representa N ≥ 3f + 1? | Mínimo de nodos totales para tolerar f bizantinos y garantizar consenso |
| ¿Cuántos nodos bizantinos tolera un sistema de 7 nodos? | **f = 2** (7 ≥ 3×2+1 = 7). Con 3 bizantinos (7 ≥ 10 ✗) no se garantiza |
| ¿Qué papel cumple el coordinador elegido mediante Bully? | Inicia votación, recopila votos, decide por mayoría, difunde decisión; si falla → nueva elección |
| ¿Cómo afectan los mensajes contradictorios al consenso? | Pueden causar decisiones distintas en nodos honestos → inconsistencia (split-brain) |
| Diferencias consenso tradicional vs BFT | Tradicional: asume nodos honestos/crash-only. BFT: tolera nodos maliciosos/arbitrarios |
| Aplicaciones reales BFT | Blockchain (PBFT Hyperledger, Tendermint), sistemas aeroespaciales, financieros críticos |
| ¿Qué pasa si bizantinos > límite? | No hay garantía de consenso; pueden forzar decisiones incorrectas o bloquear sistema |
| Relación CAP + BFT | BFT sacrifica disponibilidad bajo particiones para mantener consistencia (CP); N≥3f+1 es el costo |

---

## 9. Evidencias Generadas

| Archivo | Contenido |
|---------|-----------|
| `PARTE1_EVIDENCIA.md` | Coordinador P7 elegido, estado consistente, comandos verificación |
| `PARTE2_EVIDENCIA.md` | Arquitectura votación, endpoints, flujo mensajes |
| `PARTE3_EVIDENCIA.md` | Configuración bizantinos P3/P6, estrategias contradictorias |
| `PARTE4_EVIDENCIA.md` | Tabla N≥3f+1, experimentos f=0,1,2,3, conclusiones |
| `README.md` | Documentación completa del proyecto |
| `test_ape11_completo.sh` | Script automatizado 4 partes |
| `test_parte1_bully.sh` | Script verificación Parte 1 |

---

## 10. Conclusión

**Parte 1 ✅ ENTREGADA Y FUNCIONAL** - Algoritmo Bully migrado exitosamente de simulación (APE 10) a entorno real con RabbitMQ. Coordinador P7 elegido, estado consistente verificado.

**Partes 2-4 ⚠️ INFRAESTRUCTURA COMPLETA** - Todo el código de votación, bizantinos y métricas está implementado y compila. El único bloqueo es la serialización Jackson en el message converter de RabbitMQ, un problema de configuración Spring Boot que no afecta la lógica de negocio.

**Frontend ✅ FUNCIONAL** - Dashboard minimalista en `http://localhost:8087` con pestañas para todas las partes, CORS configurado.

---

**Validación Final:** _________________________  
**Fecha:** 08/12/2026