package iscot.server;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.RegistrationEvent;
import iscot.events.RegistrationReply;

public class ClientHandler extends Thread {

	private final Server server;
	private final Socket socket;
	private ObjectOutputStream out;
	private ObjectInputStream in;

	private int deviceId;
	private Type type;
	private Areas area;

	public ClientHandler(Server server, Socket socket) {
		this.server = server;
		this.socket = socket;
	}

	@Override
	public void run() {
		try {
			out = new ObjectOutputStream(socket.getOutputStream());
			out.flush();
			in = new ObjectInputStream(socket.getInputStream());

			if (!register()) {
				return;   // ligação recusada
			}
			System.out.println("Cliente " + deviceId + " ligado: " + type + " em " + area);

			// Fase 5: ciclo que lê os eventos do cliente (por agora só os mostra)
			while (true) {
				Object evento = in.readObject();
				System.out.println("Cliente " + deviceId + " enviou: " + evento);
			}
		} catch (IOException | ClassNotFoundException e) {
			System.out.println("Cliente " + (deviceId == 0 ? "?" : deviceId) + " desligou-se");
		} finally {
			close();
		}
	}

	private boolean register() throws IOException, ClassNotFoundException {
		Object first = in.readObject();
		if (!(first instanceof RegistrationEvent)) {
			out.writeObject(new RegistrationReply(false, 0, "O primeiro evento tem de ser um RegistrationEvent"));
			out.flush();
			return false;
		}
		RegistrationEvent reg = (RegistrationEvent) first;
		Type t = reg.getClientType();
		if (t != Type.SENSOR && t != Type.DECIDER && t != Type.ACTUATOR) {
			System.out.println("Ligação recusada: tipo inválido " + t);
			out.writeObject(new RegistrationReply(false, 0, "Tipo de dispositivo inexistente: " + t));
			out.flush();
			return false;
		}
		this.type = t;
		this.area = reg.getArea();
		this.deviceId = server.newDeviceId();
		out.writeObject(new RegistrationReply(true, deviceId, "Registado"));
		out.flush();
		return true;
	}

	private void close() {
		try {
			socket.close();
		} catch (IOException ignored) {
		}
	}
}