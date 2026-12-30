package com.empresa.consensus.model;

/**
 * Resultado de una decisión de consenso.
 */
public enum Resultado {
    COMMIT,  // Mayoría vota SI - transacción aprobada
    ABORT    // Mayoría vota NO o timeout - transacción abortada
}