# exclusion-mutua-distribuidos — APE 9: Implementación de algoritmos de exclusión mutua

## Objetivo
Ejecutar, analizar y modificar tres algoritmos clásicos de exclusión mutua distribuida (Servidor Centralizado, Ricart–Agrawala y Anillo de Token), observando cómo cada uno coordina el acceso a la sección crítica, comparando su complejidad de mensajes, puntos únicos de falla y riesgo de inanición.

## Problema que resuelve
Implementar comunicación entre procesos mediante paso de mensajes como mecanismo base para la sincronización distribuida, aplicar relojes lógicos de Lamport para establecer orden causal en Ricart y Agrawala, y analizar métricas de rendimiento y tolerancia a fallos de cada algoritmo.

## Códigos y archivos del ejercicio
```
APE 9/
├── README.md                        # Este archivo
├── APE_9_Isaac_Cartuche.pdf         # Guía de la práctica
├── algoritmos_exclusion.py          # Código base: Centralizado, Ricart–Agrawala y Anillo de Token
├── algoritmos_original.py           # Versión original sin corregir (solo para comparar)
├── inanicion_a_nodo_gloton.py       # Experimento A: nodo 0 siempre quiere la SC y se demora más
├── inanicion_b_retiene_token.py     # Experimento B: nodo 0 entra varias veces sin soltar el token
├── Dockerfile                       # Imagen Python 3.11-slim
├── docker-compose.yml               # Orquestación con profiles por algoritmo
├── capturas/                        # Capturas de pantalla de la práctica
└── salidas/                         # Salidas de consola guardadas en .txt
```

## Qué se necesita para replicar o ejecutar el ejercicio
- Docker y Docker Compose v2
- Opcional: Python 3.8+ con librerías estándar (multiprocessing, queue, time, random) para ejecución local sin Docker

### Comandos de replicación
Desde la carpeta `APE 9`:

```bash
# Construir la imagen
docker compose build

# Ejecutar Servidor Centralizado (opción 1 del menú)
docker compose run --rm centralizado | tee salidas/01_centralizado.txt

# Ejecutar Ricart–Agrawala (opción 2 del menú)
docker compose run --rm ricart-agrawala | tee salidas/02_ricart_agrawala.txt

# Ejecutar Anillo de Token (opción 3 del menú)
docker compose run --rm anillo | tee salidas/03_anillo_token.txt

# Experimento de inanición A (nodo glotón)
docker compose run --rm inanicion-a | tee salidas/04_inanicion_A.txt

# Experimento de inanición B (retiene token)
docker compose run --rm inanicion-b | tee salidas/05_inanicion_B.txt

# Ejecución local sin Docker
python3 algoritmos_exclusion.py
```

## Resultados obtenidos
- Ejecución del algoritmo de Servidor Centralizado con coordinador único gestionando solicitudes GRANT y RELEASE
- Ejecución del algoritmo de Ricart y Agrawala con relojes lógicos de Lamport, mensajes REQUEST y REPLY, y respuestas diferidas
- Ejecución del algoritmo de Anillo de Token con circulación del token entre nodos en anillo lógico
- Experimento de inanición A: análisis de nodo que siempre quiere la sección crítica y se demora más
- Experimento de inanición B: análisis de nodo que retiene el token múltiples veces seguidas

## Recursos
Cada servicio tiene asignados 4 CPUs y 4 GB de memoria, conforme a lo solicitado en la guía.

## Correcciones al código original
Cada cambio está marcado en el código con # CORRECCIÓN:
- Marca de tiempo HH:MM:SS.mmm en cada mensaje, escrita en una sola operación para evitar mezcla de líneas entre procesos
- Servidor centralizado: time.sleep en el bucle para evitar espera activa
- Ricart–Agrawala: hilo receptor por nodo, mensajes DONE para que cada nodo siga respondiendo hasta que todos terminen
- Anillo de Token: logs de cuándo un nodo recibe el token y cuándo no quiere la sección crítica

Nota: los nodos son procesos multiproceso dentro de un mismo contenedor y se comunican por multiprocessing.Queue. Docker se usa para que el entorno sea reproducible; no hay un contenedor por nodo.

## Declaración de uso de IA
Este README fue redactado y revisado con asistencia de herramientas de inteligencia artificial para la estructuración del contenido. El estudiante validó que toda la información presentada concuerda con el trabajo realizado y los documentos originales de la práctica.
