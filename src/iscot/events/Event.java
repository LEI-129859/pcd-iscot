package iscot.events;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;
import iscot.enums.Areas;
import iscot.enums.Type;

/** Base de todas as mensagens trocadas entre clientes e servidor. */
public abstract class Event implements Serializable {
    private static final long serialVersionUID = 1L;
    private final Type tipo;
    private final Areas area;
    private final LocalDateTime hora;
    private final String id = UUID.randomUUID().toString(); // identifica o evento na confirmação de consumo

    protected Event(Type tipo, Areas area) {
        this.tipo = tipo;
        this.area = area;
        this.hora = LocalDateTime.now();
    }

    public Type getTipo() { return tipo; }
    public Areas getArea() { return area; }
    public LocalDateTime getHora() { return hora; }
    public String getId() { return id; }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "[tipo=" + tipo + ", area=" + area + ", hora=" + hora;
    }
}
