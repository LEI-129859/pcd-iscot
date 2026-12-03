package iscot.client;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.Event;
import iscot.events.RegistrationEvent;
import iscot.events.RegistrationReply;

public class ServerConnection {

	private final Socket socket;
	private final ObjectOutputStream out;
	private final ObjectInputStream in;
	private final int deviceId;

	public ServerConnection(String host, int port, Type type, Areas area) throws IOException {
		socket = new Socket(host, port);
		out = new ObjectOutputStream(socket.getOutputStream());
		out.flush();
		in = new ObjectInputStream(socket.getInputStream());

		out.writeObject(new RegistrationEvent(type, area));
		out.flush();
		try {
			RegistrationReply reply = (RegistrationReply) in.readObject();
			if (!reply.isAccepted()) {
				socket.close();
				throw new IOException("Servidor recusou a ligação: " + reply.getMessage());
			}
			deviceId = reply.getDeviceId();
		} catch (ClassNotFoundException e) {
			throw new IOException(e);
		}
	}

	public int getDeviceId() { return deviceId; }

	public synchronized void send(Event event) throws IOException {
		out.writeObject(event);
		out.flush();
	}

	public ObjectInputStream getIn() { return in; }

	public void close() {
		try {
			socket.close();
		} catch (IOException ignored) {
		}
	}

	// thread para verificar quando é que o servidor cai
	public void vigiarServidor(Runnable quandoCair) {
		Thread vigia = new Thread (() -> {
			try {
				while(true) {
					in.readObject();
				}
			} catch (IOException | ClassNotFoundException e) {
                close();
				quandoCair.run();
            }
		});
		vigia.start();
	}

}