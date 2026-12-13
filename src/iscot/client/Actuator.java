package iscot.client;

import iscot.events.order.HighLevelOrderEvent;

/** Qualquer dispositivo que recebe ordens de alto nível. */
public interface Actuator {
    void receber(HighLevelOrderEvent evento);
}
