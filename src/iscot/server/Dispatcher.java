package iscot.server;

import iscot.enums.Type;
import iscot.events.Event;
import java.io.IOException;
import java.util.List;

public class Dispatcher extends Thread {

    private final Server server;
    private final EventQueue fila;
    private final Type consumidor;

    public Dispatcher(Server server, EventQueue fila, Type consumidor) {
        this.server = server;
        this.fila = fila;
        this.consumidor = consumidor;
    }

    @Override
    public void run() {
        try {
            while (true) {
                Event e = fila.take(); // bloqueia enquanto a fila está vazia
                List<ClientHandler> destinos = server.getSubscritos(consumidor, e.getArea());

                if (destinos.isEmpty()) {
                    System.out.println("Ninguém subscrito para " + e.getClass().getSimpleName()
                            + " em " + e.getArea() + ", descartado");
                }
                for (ClientHandler c : destinos) {
                    try {
                        c.send(e);
                        System.out.println("Enviado " + e.getClass().getSimpleName()
                                + " ao cliente " + c.getDeviceId());
                    } catch (IOException e1) {
                        // o cliente caiu a meio: o ClientHandler dele já o remove da lista
                        System.out.println("Falhou o envio ao cliente " + c.getDeviceId());
                    }
                }
            }
        } catch (InterruptedException ex) {
        }
    }

}
