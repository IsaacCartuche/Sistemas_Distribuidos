# APE 3 — Sincronización de Procesos: Exclusión Mutua, Semáforos y Problemas Clásicos de Concurrencia

## Objetivo
Implementar mecanismos de sincronización para resolver problemas clásicos de concurrencia: exclusión mutua con mutex y locks, semáforos contadores para controlar acceso a recursos limitados, productor-consumidor con buffers compartidos, lectores-escritores con variantes de prioridad, y cruce de puente con control direccional.

## Problema que resuelve
Coordinar el acceso concurrente de múltiples hilos o procesos a recursos compartidos evitando condiciones de carrera, interbloqueos e inanición, aplicando primitivas de sincronización en cinco escenarios independientes: estacionamiento, cajero automático, productor-consumidor, puente de un carril y centro de impresión.

## Códigos y archivos del ejercicio
```
APE3/
├── README.md                          # Este archivo
├── ape_3_Isaac_Cartuche.pdf           # Guía de la práctica
├── EJERCICIO1/                        # Estacionamiento — Semáforo contador (4 espacios, 10 vehículos)
│   ├── docker-compose.yml
│   ├── estacionamiento-backend/       # Spring Boot + Semaphore(4)
│   └── estacionamiento-frontend/      # React/Vite + Nginx
├── ejercicio2/                        # Cajero automático — Exclusión mutua (Mutex/ReentrantLock)
│   ├── docker-compose.yml
│   ├── backend-cajero/                # Spring Boot + ReentrantLock
│   └── frontend-cajero/               # HTML/JS estático + Nginx
├── EJERCICIO3/                        # Productor-Consumidor — Buffer acotado (capacidad 5)
│   ├── docker-compose.yml
│   ├── backend-productor-consumidor/
│   │   ├── almacen-service/           # Spring Boot: BufferAcotado (Semaphore + Mutex)
│   │   ├── productor-service/         # Spring Boot: produce piezas
│   │   └── consumidor-service/        # Spring Boot: consume piezas
│   └── frontend-productor-consumidor/ # HTML estático + Nginx
├── Ejercicio4/                        # Cruce de vehículos — Control direccional (Mutex + Condition)
│   ├── docker-compose.yml
│   ├── puente-backend/                # Spring Boot: PuenteService (ReentrantLock fair + Condition)
│   ├── puente-frontend/               # React + Nginx
│   └── README.md                      # Documentación completa existente
└── ejercicio5/                        # Centro de impresión — Sincronización por etapas (3 semáforos)
    ├── docker-compose.yml
    ├── backend-impresion/             # Spring Boot: 3 Semaphores (turno_diseño=1, revisión=0, impresión=0)
    └── frontend-impresion/            # HTML/JS estático + Nginx
```

## Qué se necesita para replicar o ejecutar el ejercicio
- Docker y Docker Compose
- Java 17 y Maven (para construir las imágenes de los backends Spring Boot)

### Comandos de replicación
Desde la carpeta `APE3`, ejecutar cada ejercicio por separado:

```bash
# Ejercicio 1: Estacionamiento
cd EJERCICIO1 && docker compose up --build

# Ejercicio 2: Cajero automático
cd ejercicio2 && docker compose up --build

# Ejercicio 3: Productor-Consumidor
cd EJERCICIO3 && docker compose up --build

# Ejercicio 4: Puente
cd Ejercicio4 && docker compose up --build

# Ejercicio 5: Centro de impresión
cd ejercicio5 && docker compose up --build
```

## Resultados obtenidos
- Ejercicio 1: nunca más de 4 vehículos simultáneos en el estacionamiento (Semaphore(4))
- Ejercicio 2: saldo final consistente de 650 con exclusión mutua (ReentrantLock)
- Ejercicio 3: buffer nunca excede capacidad 5 ni baja de 0; todas las piezas consumidas (Semaphore + Mutex)
- Ejercicio 4: nunca vehículos de direcciones opuestas simultáneos en el puente; fairness por lotes (ReentrantLock fair + Condition)
- Ejercicio 5: orden estricto Diseño → Revisión → Impresión por documento (3 semáforos encadenados)

## Criterios de verificación por ejercicio
- Estacionamiento: 4 espacios, 10 vehículos concurrentes, nunca más de 4 simultáneos
- Cajero: saldo inicial 1000, 3 hilos (retiro 300, retiro 250, depósito 200), saldo final siempre 650
- Productor-Consumidor: buffer capacidad 5, 2 productores, 2 consumidores, buffer nunca mayor a 5 ni menor a 0
- Puente: un carril, dirección única activa, anti-inanición, nunca vehículos de direcciones opuestas simultáneas
- Impresión: 3 etapas secuenciales por documento, orden estricto D→R→I

## Preguntas de control
1. ¿Qué es una condición de carrera?
2. Diferencia fundamental entre semáforo binario y mutex
3. ¿Qué es un interbloqueo (deadlock) y las 4 condiciones de Coffman?

## Declaración de uso de IA
Este README fue redactado y revisado con asistencia de herramientas de inteligencia artificial para la estructuración del contenido. El estudiante validó que toda la información presentada concuerda con el trabajo realizado y los documentos originales de la práctica.
