package iscot.events;

import java.io.Serializable;

/**
 * Enviada por um decisor ou atuador ao servidor depois de consumir um evento.
 * O servidor usa-a para fazer countdown() no latch desse evento.
 */
public class ConsumptionAck implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String idEvento;

    public ConsumptionAck(String idEvento) {
        this.idEvento = idEvento;
    }

    public String getIdEvento() { return idEvento; }
}
