package iscot.server;

import iscot.enums.Type;
import iscot.events.Event;
import java.util.List;

public class Dispatcher extends Thread {

    private final Server server;
    private final EventQueue fila;
    private final Type consumidor;

    private static final int TEMPO_LIMITE = 5000; // ms

    public Dispatcher(Server server, EventQueue fila, Type consumidor) {
        this.server = server;
        this.fila = fila;
        this.consumidor = consumidor;
    }

    @Override
    public void run() {
        try {
            while (true) {
                Event e = fila.peek(); // bloqueia enquanto a fila está vazia
                List<ClientHandler> destinos = server.getSubscritos(consumidor, e.getArea());

                ModifiedCountdownLatch latch = new ModifiedCountdownLatch(destinos.size());

                for (ClientHandler c : destinos) {
                    c.entregar(e, latch);
                }

                latch.await(TEMPO_LIMITE);
                fila.removeHead();

                if (destinos.isEmpty()) {
                    System.out.println("Ninguém subscrito para " + e.getClass().getSimpleName()
                            + " em " + e.getArea() + ", descartado");
                }
            }
        } catch (InterruptedException ex) {
        }
    }

}
