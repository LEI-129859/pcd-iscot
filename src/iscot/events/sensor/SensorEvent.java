package iscot.events.sensor;

import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.Event;

/** Leitura de um sensor (o valor depende do sensor: lux, ºC ou %). */
public abstract class SensorEvent extends Event {
    private static final long serialVersionUID = 1L;
    private final double valor;

    protected SensorEvent(Areas area, double valor) {
        super(Type.SENSOR, area);
        this.valor = valor;
    }

    public double getValor() { return valor; }

    @Override
    public String toString() { return super.toString() + ", valor=" + valor + "]"; }
}
