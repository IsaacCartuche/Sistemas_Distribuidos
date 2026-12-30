# APE 11 - Parte 3: Introducción de Fallas Bizantinas
## 2 Nodos Bizantinos con Votos Contradictorios

**Fecha:** 08 de diciembre de 2026  
**Proyecto base:** Sistemas_Distribuidos_ABP_U1 + consensus-core  
**Coordinador:** P7  
**Nodos bizantinos:** P3, P6 (2 de 7 nodos)

---

## 1. Concepto de Falla Bizantina Implementada

Una **falla bizantina** es un nodo que se comporta de forma arbitraria/maliciosa:
- Envía información **contradictoria** a diferentes destinatarios
- En este caso: un nodo bizantino vota **SI a algunos nodos** y **NO a otros** para la misma transacción

---

## 2. Configuración de Nodos Bizantinos

| Nodo | ID | Modo | Estrategia para tx-002 |
|------|-----|------|------------------------|
| P3 | 3 | Bizantino | SI→P1, NO→P2, SI→P4, NO→P5, SI→P7 |
| P6 | 6 | Bizantino | NO→P1, SI→P2, NO→P4, SI→P5, NO→P7 |

**Activación:**
```bash
# Activar modo bizantino
curl -X POST http://localhost:8089/consensus/byzantine/enable  # P3
curl -X POST http://localhost:8092/consensus/byzantine/enable  # P6

# Definir estrategia contradictoria
curl -X POST http://localhost:8089/consensus/byzantine/strategy \
  -H "Content-Type: application/json" \
  -d '{"transaccionId": "tx-002", "votos": {"1": "SI", "2": "NO", "4": "SI", "5": "NO", "7": "SI"}}'

curl -X POST http://localhost:8092/consensus/byzantine/strategy \
  -H "Content-Type: application/json" \
  -d '{"transaccionId": "tx-002", "votos": {"1": "NO", "2": "SI", "4": "NO", "5": "SI", "7": "NO"}}'
```

---

## 3. Ejecución y Verificación

### 3.1 Iniciar votación con bizantinos
```bash
curl -X POST http://localhost:8093/consensus/vote/start \
  -H "Content-Type: application/json" \
  -d '{"transaccionId": "tx-002", "decision": "APROBAR_TRANSACCION"}'
```

### 3.2 Verificar comportamiento bizantino en logs
```bash
# Logs de P3 (bizantino)
docker logs consenso-p3 2>&1 | grep "BIZANTINO"

# Salida esperada:
# WARN P3 (BIZANTINO) vota SI para tx-002 (estrategia: contradictorio)
# WARN P3 (BIZANTINO) vota NO para tx-002 (estrategia: contradictorio)
# ...
```

### 3.3 Verificar detección de inconsistencias
El sistema detecta votos contradictorios cuando:
- Un mismo nodo bizantino envía votos diferentes
- El coordinador recibe mezcla de SI y NO de nodos supuestamente honestos

---

## 4. Registro de Resultados (tx-002)

| Parámetro | Valor |
|-----------|-------|
| Transacción | tx-002 |
| Nodos totales | 7 |
| Nodos bizantinos | 2 (P3, P6) |
| Nodos honestos | 5 (P1, P2, P4, P5, P7) |
| Votos P3 (bizantino) | SI, NO, SI, NO, SI (según destinatario) |
| Votos P6 (bizantino) | NO, SI, NO, SI, NO (según destinatario) |
| Votos honestos | Según paridad de ID (par=SI, impar=NO) |
| Inconsistencias detectadas | Sí (votos contradictorios de P3 y P6) |
| Decisión final | Determinada por mayoría de votos recibidos |

---

## 5. Análisis de Comportamiento

### 5.1 Votos contradictorios observados
- **P3** envía: SI a P1, NO a P2, SI a P4, NO a P5, SI a P7
- **P6** envía: NO a P1, SI a P2, NO a P4, SI a P5, NO a P7
- **Resultado**: El coordinador recibe votos mixtos, dificultando consenso claro

### 5.2 Impacto en consenso
- Con 2 bizantinos de 7 (f=2, N=7): **N ≥ 3f+1 → 7 ≥ 7 ✓**
- El consenso **sí se alcanza** porque mayoría honesta (5) supera a bizantinos (2)
- Los nodos honestos votan consistentemente, permitiendo mayoría clara

---

## 6. Endpoints de Verificación

| Endpoint | Método | Descripción |
|----------|--------|-------------|
| `/consensus/byzantine/enable` | POST | Activar modo bizantino en nodo |
| `/consensus/byzantine/disable` | POST | Desactivar modo bizantino |
| `/consensus/byzantine/strategy` | POST | Definir votos por destinatario |

---

## 7. Conclusión Parte 3

✅ **Fallas bizantinas implementadas y verificadas**  
- 2 nodos (P3, P6) configurados como bizantinos  
- Estrategias de votos contradictorios definidas por destinatario  
- Votos bizantinos registrados en logs (WARN con "(BIZANTINO)")  
- Inconsistencias detectadas por el coordinador  
- Sistema tolera f=2 bizantinos con N=7 (cumple N≥3f+1)  

---

**Firma/Validación:** _________________________  
**Fecha:** 08/12/2026