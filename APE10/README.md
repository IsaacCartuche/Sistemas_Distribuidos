# APE 10 — Algoritmo de Elección de Coordinador (Bully Algorithm)

## Objetivo
Implementar y analizar el funcionamiento del Algoritmo Bully para la elección dinámica de un coordinador en un sistema distribuido, comprendiendo el proceso de elección de líder, simulando fallas del coordinador y observando el proceso de recuperación, y analizando el intercambio de mensajes y el tiempo requerido para la elección de un nuevo coordinador.

## Problema que resuelve
En un sistema distribuido, cuando el proceso coordinador falla, los procesos restantes deben acordar un nuevo líder de forma autónoma. El Algoritmo Bully permite que el proceso de mayor ID entre los activos se convierta en el nuevo coordinador, asegurando que el sistema recupere su capacidad de coordinación tras una falla.

## Códigos y archivos del ejercicio
```
APE10/
├── README.md                        # Este archivo
├── APE_10_Isaac_Cartuche.pdf        # Guía de la práctica
├── Dockerfile                       # Imagen eclipse-temurin:17-jre con compilación y ejecución
├── docker-compose.yml               # Orquestación del simulador Bully
├── out/
│   ├── comparacion.csv              # Resultados de la comparación por número de procesos
│   └── salida_consola.txt           # Salida de consola de los escenarios
└── src/
    ├── Main.java                    # Punto de entrada; ejecuta escenarios A-D y comparación
    ├── Proceso.java                 # Proceso distribuido simulado con lógica Bully
    ├── Red.java                     # Red simulada (entrega de mensajes, bitácora, métricas)
    ├── Mensaje.java                 # Registro inmutable de mensajes (tiempo, origen, destino, tipo)
    └── TipoMensaje.java             # Enum: ELECTION, OK, COORDINATOR
```

## Qué se necesita para replicar o ejecutar el ejercicio
- Docker y Docker Compose (recomendado)
- Opcional: Java 17+ para ejecución local sin Docker

### Comandos de replicación
Desde la carpeta `APE10`:

```bash
# Construir y ejecutar con Docker
docker compose up --build

# Ejecución local sin Docker
cd src
javac *.java
java Main
```

## Resultados obtenidos
El programa ejecuta cuatro escenarios de elección:
- Escenario A: falla del coordinador P5, detectado por P2
- Escenario B: fallas simultáneas de P5 y P4, detectado por P2
- Escenario C: falla de P5, detectado por P4 (mejor caso)
- Escenario D: el proceso de mayor ID (P5) está activo, elección de prueba

Además, genera una comparación por número de procesos (N = 3, 5, 10, 20, 50, 100, 200, 500) midiendo:
- Cantidad de mensajes ELECTION, OK y COORDINATOR
- Tiempo de convergencia virtual en milisegundos
- Tiempo real de CPU en microsegundos
- Coherencia de estado en procesos activos

Los resultados se guardan en out/comparacion.csv y la salida de consola en out/salida_consola.txt.

El algoritmo confirma que:
- El proceso de mayor ID entre los activos se proclama coordinador
- Todos los procesos activos terminan con un estado consistente (mismo coordinador conocido)
- La cantidad de mensajes sigue la fórmula teórica para el algoritmo Bully

## Declaración de uso de IA
Este README fue redactado y revisado con asistencia de herramientas de inteligencia artificial para la estructuración del contenido. El estudiante validó que toda la información presentada concuerda con el trabajo realizado y los documentos originales de la práctica.
