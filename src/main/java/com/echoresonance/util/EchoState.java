package com.echoresonance.util;

/**
 * Estados possíveis de um Echo Resonator.
 *
 * Transições válidas (conforme especificação aprovada):
 *   IDLE      -> RECORDING
 *   RECORDING -> IDLE
 *   IDLE      -> PLAYING
 *   PLAYING   -> IDLE
 *
 * Transições PROIBIDAS (devem ser rejeitadas pelo código que
 * manipula o estado, ex: EchoResonatorBlockEntity):
 *   RECORDING -> RECORDING
 *   PLAYING   -> PLAYING
 *   RECORDING -> PLAYING (direto, sem passar por IDLE)
 */
public enum EchoState {
    IDLE,
    RECORDING,
    PLAYING
}
