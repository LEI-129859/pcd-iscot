package iscot.server;

import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.Event;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Servidor central (message broker). Cada área da casa é um tópico com duas filas:
 * uma para as leituras dos sensores e outra para as ordens dos decisores.
 */
public class Server {

    private final int porto;
    private int proximoId = 1;
    private final Map<Areas, EventQueue> filasSensores = new HashMap<>();
    private final Map<Areas, EventQueue> filasOrdens = new HashMap<>();
    private final List<ClientHandler> clientes = new ArrayList<>();

    public Server(int porto) {
        this.porto = porto;
        for (Areas a : Areas.values()) {
            filasSensores.put(a, new EventQueue());
            filasOrdens.put(a, new EventQueue());
        }
    }

    public synchronized void adicionarCliente(ClientHandler c) {
        clientes.add(c);
    }

    public synchronized void removerCliente(ClientHandler c) {
        clientes.remove(c);
    }

    /** Clientes de um tipo registados numa área (quem deve receber os eventos desse tópico). */
    public synchronized List<ClientHandler> getSubscritos(Type tipo, Areas area) {
        List<ClientHandler> resultado = new ArrayList<>();
        for (ClientHandler c : clientes) {
            if (c.getTipo() == tipo && c.getArea() == area) {
                resultado.add(c);
            }
        }
        return resultado;
    }

    public void publicar(Type tipo, Event e) {
        Map<Areas, EventQueue> filas = (tipo == Type.SENSOR) ? filasSensores : filasOrdens;
        filas.get(e.getArea()).adicionar(e);
    }

    public synchronized int novoIdDispositivo() {
        return proximoId++;
    }

    public void arrancar() throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(porto)) {
            // um Dispatcher por fila: sensores -> decisores e decisores -> atuadores
            for (Areas a : Areas.values()) {
                new Dispatcher(this, filasSensores.get(a), Type.DECIDER).start();
                new Dispatcher(this, filasOrdens.get(a), Type.ACTUATOR).start();
            }
            System.out.println("Servidor à espera de clientes no porto " + porto);
            while (true) {
                Socket socket = serverSocket.accept();
                new ClientHandler(this, socket).start();   // uma thread por cliente
            }
        }
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            System.err.println("Uso: Server PORTO");
            return;
        }
        new Server(Integer.parseInt(args[0])).arrancar();
    }
}
