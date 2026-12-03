package iscot.server;

import java.util.LinkedList;

import iscot.events.Event;

/**
 * Fila de eventos de um tópico, partilhada entre threads.
 *
 * A coordenação é feita à mão com synchronized, wait e notifyAll
 * (o enunciado não deixa usar java.util.concurrent).
 *
 * - put(evento): quem publica (ClientHandler de um sensor ou decisor) junta
 *   o evento ao fim da fila e acorda quem está à espera.
 * - take(): retira o evento da cabeça; se a fila estiver vazia, espera.
 * - peek() + removeHead(): para a fase 7. O evento fica à cabeça enquanto os
 *   clientes subscritos o consomem (latch) e só depois é removido.
 */
public class EventQueue {

	private final LinkedList<Event> events = new LinkedList<>();

	/** Junta um evento ao fim da fila e acorda as threads à espera. */
	public synchronized void put(Event event) {
		if (event == null)
			throw new IllegalArgumentException("Evento nulo");
		events.addLast(event);
		notifyAll();
	}

	/** Retira e devolve o evento da cabeça. Espera enquanto a fila está vazia. */
	public synchronized Event take() throws InterruptedException {
		while (events.isEmpty()) {
			wait();
		}
		return events.removeFirst();
	}

	/** Devolve o evento da cabeça sem o retirar. Espera enquanto a fila está vazia. */
	public synchronized Event peek() throws InterruptedException {
		while (events.isEmpty()) {
			wait();
		}
		return events.getFirst();
	}

	/** Remove o evento da cabeça (depois de consumido por todos). */
	public synchronized Event removeHead() {
		if (events.isEmpty())
			throw new IllegalStateException("Fila vazia");
		return events.removeFirst();
	}

	public synchronized int size() {
		return events.size();
	}

	public synchronized boolean isEmpty() {
		return events.isEmpty();
	}
}
