package hn.uth.poo.mantenpro.modelo;

/**
 * Estados de un ticket. El flujo permitido es ABIERTO -> EN_PROCESO -> CERRADO.
 * Un ticket CERRADO ya no cambia de estado.
 */
public enum EstadoTicket {
    ABIERTO, EN_PROCESO, CERRADO;

    /** Indica si se permite pasar de este estado al estado destino. */
    public boolean puedeCambiarA(EstadoTicket destino) {
        switch (this) {
            case ABIERTO:
                return destino == EN_PROCESO;
            case EN_PROCESO:
                return destino == CERRADO;
            default:
                return false; // CERRADO no cambia
        }
    }
}
