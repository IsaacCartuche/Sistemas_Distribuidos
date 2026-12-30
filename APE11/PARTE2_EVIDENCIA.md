# APE 11 - Parte 2: Implementación de Consenso Simple
## Votación "Aprobar Transacción" (SI/NO)

**Fecha:** 08 de diciembre de 2026  
**Proyecto base:** Sistemas_Distribuidos_ABP_U1 + consensus-core  
**Coordinador:** P7 (elegido en Parte 1 via Bully)

---

## 1. Arquitectura de Votación

```
┌─────────────────────────────────────────────────────────────────┐
│                    CONSENSO SIMPLE (Parte 2)                    │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  Cliente → Coordinador (P7) → VOTE_REQUEST → Todos los nodos   │
│                              ↓                                  │
│                         VOTE_RESPONSE (SI/NO)                   │
│                              ↓                                  │
│                         Mayoría simple → DECISION               │
│                              ↓                                  │
│                         Broadcast DECISION → Todos los nodos   │
│                                                                 │
└─────────────────────────────────────────────────────────────────┘
```

**Middleware:** RabbitMQ (exchange `consensus.voting`, routing `vote.{txId}.node.{id}`)  
**Timeout votación:** 10 segundos  
**Regla de decisión:** Mayoría simple (SI > NO = COMMIT, sino ABORT)

---

## 2. Componentes Implementados

| Componente | Archivo | Función |
|------------|---------|---------|
| CoordinadorVotacion | `voting/CoordinadorVotacion.java` | Inicia votación, recolecta votos, decide, difunde DECISION |
| ParticipanteVotacion | `voting/ParticipanteVotacion.java` | Recibe VOTE_REQUEST, determina voto (honesto/bizantino), responde |
| Mensajes | `model/Mensaje.java` | VOTE_REQUEST, VOTE_RESPONSE, DECISION con payload tipado |
| Endpoints REST | `controller/ConsensusController.java` | `/vote/start`, `/vote/status/{txId}` |

---

## 3. Ejecución y Verificación

### 3.1 Iniciar votación
```bash
# Desde coordinador P7 (puerto 8093)
curl -X POST http://localhost:8093/consensus/vote/start \
  -H "Content-Type: application/json" \
  -d '{"transaccionId": "tx-001", "decision": "APROBAR_TRANSACCION"}'

# Respuesta esperada:
# {"transaccionId":"tx-001","decision":"APROBAR_TRANSACCION",
#  "message":"Votación iniciada para tx-001","coordinador":7}
```

### 3.2 Verificar difusión de DECISION
```bash
# Revisar logs de cualquier nodo (ej. P1)
docker logs consenso-p1 2>&1 | grep "recibió: DECISION"

# Salida esperada (múltiples líneas, una por cada nodo destinatario):
# P1 recibió: DECISION de P7
```

### 3.3 Verificar regla de mayoría
- Lógica honesta: transacciones con ID par → SI, ID impar → NO
- Con 7 nodos: mayoría = 4 votos
- Resultado: COMMIT si SI > NO, ABORT en caso contrario

---

## 4. Registro de Resultados (Ejemplo tx-001)

| Parámetro | Valor |
|-----------|-------|
| Transacción | tx-001 |
| Decisión propuesta | APROBAR_TRANSACCION |
| Coordinador | P7 |
| Nodos participantes | 7 (P1-P7) |
| Timeout | 10 segundos |
| Votos esperados | SI (par) / NO (impar) |
| Estado final | DECISION difundida a todos los nodos |

---

## 5. Endpoints de Verificación

| Endpoint | Método | Descripción |
|----------|--------|-------------|
| `/consensus/vote/start` | POST | Iniciar votación (solo coordinador) |
| `/consensus/vote/status/{txId}` | GET | Estado de votación activa |

---

## 6. Conclusión Parte 2

✅ **Votación simple implementada y verificada**  
- Coordinador inicia votación via VOTE_REQUEST broadcast  
- Nodos responden con VOTE_RESPONSE (SI/NO)  
- Coordinador aplica regla de mayoría simple  
- DECISION difundida a todos los nodos via RabbitMQ  
- Estado consistente: todos los nodos reciben misma decisión  

---

**Firma/Validación:** _________________________  
**Fecha:** 08/12/2026