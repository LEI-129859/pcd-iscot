package iscot.server;

import iscot.enums.Type;
import iscot.events.Event;
import java.util.List;

/**
 * Consome uma fila (um tópico): entrega o evento da cabeça a todos os subscritores
 * e só passa ao seguinte quando todos confirmarem ou quando acabar o tempo limite.
 */
public class Dispatcher extends Thread {

    private final Server servidor;
    private final EventQueue fila;
    private final Type consumidor;

    private static final int TEMPO_LIMITE = 5000; // ms

    public Dispatcher(Server servidor, EventQueue fila, Type consumidor) {
        this.servidor = servidor;
        this.fila = fila;
        this.consumidor = consumidor;
    }

    @Override
    public void run() {
        try {
            while (true) {
                Event e = fila.consultarCabeca(); // bloqueia enquanto a fila está vazia
                List<ClientHandler> destinos = servidor.getSubscritos(consumidor, e.getArea());

                ModifiedCountdownLatch latch = new ModifiedCountdownLatch(destinos.size());

                for (ClientHandler c : destinos) {
                    c.entregar(e, latch);
                }

                latch.await(TEMPO_LIMITE);
                fila.removerCabeca();

                if (destinos.isEmpty()) {
                    System.out.println("Ninguém subscrito para " + e.getClass().getSimpleName()
                            + " em " + e.getArea() + ", descartado");
                }
            }
        } catch (InterruptedException ex) {
        }
    }
}
