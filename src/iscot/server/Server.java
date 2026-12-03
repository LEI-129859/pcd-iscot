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

public class Server {

	private final int port;
	private int nextDeviceId = 1;
	private final Map<Type, EventQueue> filas = new HashMap<>();
	private final List<ClientHandler> clientes = new ArrayList<>();

	public Server(int port) {
		this.port = port;
		filas.put(Type.SENSOR, new EventQueue());
		filas.put(Type.DECIDER, new EventQueue());
		filas.put(Type.ACTUATOR, new EventQueue());
	}
	
	public EventQueue getFila(Type tipo) {
		return filas.get(tipo);
	}

	public synchronized void addClient(ClientHandler c){
		clientes.add(c);
	}

	public synchronized void removeClient(ClientHandler c) {
		clientes.remove(c);
	}

	public synchronized List<ClientHandler> getSubscritos(Type tipo, Areas area) {
		List<ClientHandler> r = new ArrayList<>();
		for (ClientHandler c : clientes) {
			if (c.getType() == tipo && c.getArea() == area) {
				r.add(c);
			} 
		}
		return r;
	}

	public void publicar(Type tipo, Event e) {
		filas.get(tipo).put(e);
	}

	public synchronized int newDeviceId() {
		return nextDeviceId++;
	}

	public void run() throws IOException {
		try (ServerSocket serverSocket = new ServerSocket(port)) {
			// arranca quem tira eventos de cada fila e os entrega aos clientes certos
			new Dispatcher(this, filas.get(Type.SENSOR), Type.DECIDER).start();     // sensores -> decisores
			new Dispatcher(this, filas.get(Type.DECIDER), Type.ACTUATOR).start();   // decisores -> atuadores
			System.out.println("Servidor à espera de clientes no porto " + port);
			while (true) {
				Socket socket = serverSocket.accept();
				new ClientHandler(this, socket).start();   // uma thread por cliente
			}
		}
	}

	public static void main(String[] args) throws IOException {
		if (args.length != 1) {
			System.err.println("Uso: Server PORT");
			return;
		}
		new Server(Integer.parseInt(args[0])).run();
	}
}