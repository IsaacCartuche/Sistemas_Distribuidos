#!/bin/bash
# Script simplificado para probar la Parte 1 del APE 11
# Usa docker run directo para lanzar múltiples nodos de consenso

set -e

echo "=================================================================="
echo "APE 11 - Parte 1: Verificación de Coordinador Activo (Bully)"
echo "=================================================================="

PROJECT_DIR="$HOME/Documents/Distribuidos/APE11"
cd "$PROJECT_DIR"

TOTAL_NODES=7
RABBITMQ_HOST="localhost"
RABBITMQ_PORT=5672

# 1. Verificar/Levantar RabbitMQ
echo "[1/4] Verificando RabbitMQ..."
if ! docker ps | grep -q rabbitmq; then
    echo "    Levantando RabbitMQ..."
    docker run -d --name rabbitmq \
        -p 5672:5672 -p 15672:15672 \
        -e RABBITMQ_DEFAULT_USER=admin \
        -e RABBITMQ_DEFAULT_PASS=admin123 \
        rabbitmq:3-management-alpine
    sleep 10
else
    echo "    RabbitMQ ya está corriendo."
fi

# 2. Construir imagen consenso-core
echo "[2/4] Construyendo imagen consenso-core..."
docker build -t consenso-core:ape11 ./consensus-core

# 3. Lanzar nodos de consenso (P1..P7) en puertos 8087-8093
echo "[3/4] Lanzando $TOTAL_NODES nodos de consenso..."
for i in $(seq 1 $TOTAL_NODES); do
    PORT=$((8087 + i - 1))
    docker run -d --name consenso-p$i \
        --network host \
        -e NODE_ID=$i \
        -e TOTAL_NODES=$TOTAL_NODES \
        -e RABBITMQ_HOST=$RABBITMQ_HOST \
        -e RABBITMQ_PORT=$RABBITMQ_PORT \
        -e RABBITMQ_USER=admin \
        -e RABBITMQ_PASS=admin123 \
        consenso-core:ape11
    echo "    Nodo P$i -> puerto $PORT"
    sleep 2
done

# Esperar convergencia
echo "    Esperando convergencia de elección (10s)..."
sleep 10

# 4. Verificar coordinador
echo "[4/4] Verificando coordinador elegido..."
echo ""
COORDINADOR=-1
for i in $(seq 1 $TOTAL_NODES); do
    PORT=$((8087 + i - 1))
    RESPONSE=$(curl -s "http://localhost:$PORT/consensus/leader" 2>/dev/null || echo '{"error":"no response"}')
    LEADER=$(echo "$RESPONSE" | grep -o '"leaderId":[0-9]*' | cut -d: -f2)
    IS_LEADER=$(echo "$RESPONSE" | grep -o '"isLeader":true')
    ACTIVE=$(echo "$RESPONSE" | grep -o '"active":true')
    printf "    Nodo P%-2d (puerto %d): leaderId=%-2s  isLeader=%-5s  active=%-5s\n" \
        $i $PORT "${LEADER:-?}" "${IS_LEADER:-false}" "${ACTIVE:-false}"
    if [ "$IS_LEADER" = '"isLeader":true' ]; then
        COORDINADOR=$i
    fi
done

echo ""
echo "=================================================================="
if [ $COORDINADOR -ne -1 ]; then
    echo "✅ RESULTADO PARTE 1: COORDINADOR ELEGIDO = P$COORDINADOR"
    echo "✅ Se verificó existencia de coordinador activo mediante Bully"
    echo "✅ Parte 1 COMPLETADA"
else
    echo "⚠️  No se detectó coordinador único"
    echo "   Revisar logs: docker logs consenso-p1"
fi
echo "=================================================================="

# Mostrar logs relevantes
echo ""
echo "=== Traza de elección (nodos 1-3) ==="
for i in 1 2 3; do
    echo "--- Nodo P$i ---"
    docker logs consenso-p$i 2>&1 | grep -E "(inicia ELECCIÓN|se proclama COORDINADOR|actualiza coordinador|detecta que el coordinador)" | head -5
done

# Cleanup hint
echo ""
echo "Para limpiar: docker rm -f consenso-p{1..7} rabbitmq"