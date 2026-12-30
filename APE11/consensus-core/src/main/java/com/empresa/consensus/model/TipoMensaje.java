package com.empresa.consensus.model;

/**
 * Tipos de mensaje para el algoritmo Bully y consenso BFT.
 * Adaptado de APE 10 para entorno real con RabbitMQ.
 */
public enum TipoMensaje {
    // Algoritmo Bully - Elección de líder
    ELECTION,     // "Quiero iniciar una elección, ¿hay alguien con ID mayor que yo?"
    OK,           // "Estoy activo y tengo ID mayor; yo me encargo"
    COORDINATOR,  // "Soy el nuevo coordinador"

    // Consenso simple - Votación
    VOTE_REQUEST,   // Coordinador solicita voto para una decisión
    VOTE_RESPONSE,  // Nodo responde con su voto (SI/NO)
    DECISION,       // Coordinador difunde la decisión final

    // Fallas bizantinas
    BYZANTINE_VOTE  // Voto manipulado por nodo bizantino (para análisis)
}