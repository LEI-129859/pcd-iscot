package iscot.events;

import iscot.enums.Areas;
import iscot.enums.Type;

/** Primeira mensagem de cada cliente: diz ao servidor o seu tipo e a sua área. */
public class RegistrationEvent extends Event {
    private static final long serialVersionUID = 1L;
    private final Type tipoCliente;

    public RegistrationEvent(Type tipoCliente, Areas area) {
        super(tipoCliente, area);
        this.tipoCliente = tipoCliente;
    }

    public Type getTipoCliente() { return tipoCliente; }

    @Override
    public String toString() { return super.toString() + ", tipoCliente=" + tipoCliente + "]"; }
}
