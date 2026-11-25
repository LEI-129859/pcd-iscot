package iscot.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {

	private final int port;
	private int nextDeviceId = 1;

	public Server(int port) {
		this.port = port;
	}

	public synchronized int newDeviceId() {
		return nextDeviceId++;
	}

	public void run() throws IOException {
		try (ServerSocket serverSocket = new ServerSocket(port)) {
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