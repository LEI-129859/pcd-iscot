package iscot.events;

import java.io.Serializable;

/**
 * Enviada por um decisor ou atuador ao servidor depois de consumir um evento.
 * O servidor usa-a para fazer countdown() no latch desse evento.
 */
public class ConsumptionAck implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String eventId;

    public ConsumptionAck(String eventId) {
        this.eventId = eventId;
    }

    public String getEventId() { return eventId; }
}
