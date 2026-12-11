package iscot.server;

import java.util.LinkedList;

import iscot.events.Event;

/**
 * Fila de eventos de um tópico, partilhada entre threads.
 *
 * A coordenação é feita à mão com synchronized, wait e notifyAll
 * (o enunciado não deixa usar java.util.concurrent).
 *
 * - adicionar(evento): quem publica (ClientHandler de um sensor ou decisor) junta
 *   o evento ao fim da fila e acorda quem está à espera.
 * - consultarCabeca() + removerCabeca(): o Dispatcher vê o evento da cabeça,
 *   entrega-o aos subscritores e só o remove depois de todos confirmarem (ou do timeout).
 */
public class EventQueue {

    private final LinkedList<Event> eventos = new LinkedList<>();

    /** Junta um evento ao fim da fila e acorda as threads à espera. */
    public synchronized void adicionar(Event evento) {
        if (evento == null)
            throw new IllegalArgumentException("Evento nulo");
        eventos.addLast(evento);
        notifyAll();
    }

    /** Devolve o evento da cabeça sem o retirar. Espera enquanto a fila está vazia. */
    public synchronized Event consultarCabeca() throws InterruptedException {
        while (eventos.isEmpty()) {
            wait();
        }
        return eventos.getFirst();
    }

    /** Remove o evento da cabeça (depois de consumido por todos). */
    public synchronized Event removerCabeca() {
        if (eventos.isEmpty())
            throw new IllegalStateException("Fila vazia");
        return eventos.removeFirst();
    }
}
