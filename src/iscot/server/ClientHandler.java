package iscot.server;

import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.ConsumptionAck;
import iscot.events.Event;
import iscot.events.RegistrationEvent;
import iscot.events.RegistrationReply;
import iscot.events.order.HighLevelOrderEvent;
import iscot.events.sensor.SensorEvent;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ClientHandler extends Thread {

    private final Server server;
    private final Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    private int deviceId;
    private Type type;
    private Areas area;

    // evento que este cliente tem de confirmar e o latch onde se faz o countdown
    private Event pendente;
    private ModifiedCountdownLatch latchPendente;

    public ClientHandler(Server server, Socket socket) {
        this.server = server;
        this.socket = socket;
    }

    private boolean tipoValido(Event e) {
        if (type == Type.SENSOR) {
            return e instanceof SensorEvent;
        }
        if (type == Type.DECIDER) {
            return e instanceof HighLevelOrderEvent;
        }
        return false; // ACTUATOR não publica nada (até à fase 8)
    }

    public void entregar(Event e, ModifiedCountdownLatch latch) {
        synchronized (this) {
            // regista antes de enviar, para a confirmação nunca chegar antes do registo
            pendente = e;
            latchPendente = latch;
        }
        try {
            send(e);
            System.out.println("Enviado " + e.getClass().getSimpleName() + " ao cliente " + deviceId);
        } catch (IOException ex) {
            System.out.println("Falhou o envio ao cliente " + deviceId);
            libertarPendente(); // não vai confirmar: não vale a pena esperar por ele
            server.removeClient(this);
            close();
        }
    }

    /**
     * Chamado pela thread deste cliente quando ele confirma o consumo de um
     * evento.
     */
    private synchronized void confirmar(ConsumptionAck ack) {
        if (pendente == null || !pendente.getId().equals(ack.getEventId())) {
            return; // confirmação atrasada: o evento já tinha expirado por timeout
        }
        latchPendente.countdown();
        pendente = null;
        latchPendente = null;
    }

    private synchronized void libertarPendente() {
        if (latchPendente != null) {
            latchPendente.countdown();
        }
        pendente = null;
        latchPendente = null;
    }

    @Override
    public void run() {
        try {
            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(socket.getInputStream());

            if (!register()) {
                return; // ligação recusada
            }
            System.out.println("Cliente " + deviceId + " ligado: " + type + " em " + area);
            server.addClient(this);

            // ciclo que lê os eventos que o cliente envia, até ele se desligar
            while (true) {
                Object recebido = in.readObject();
                if (recebido instanceof ConsumptionAck) {
                    confirmar((ConsumptionAck) recebido);
                    continue;
                }
                Event evento = (Event) recebido;
                System.out.println("Recebido do cliente " + deviceId + " " + evento);

                if (tipoValido(evento)) {
                    server.publicar(type, evento);
                } else {
                    System.out.println("Aviso: o cliente " + deviceId + " (" + type
                            + ") não pode publicar " + evento.getClass().getSimpleName() + ", ignorado");
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Cliente " + (deviceId == 0 ? "?" : deviceId) + " desligou-se");
        } finally {
            server.removeClient(this);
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

    public Type getType() {
        return type;
    }

    public Areas getArea() {
        return area;
    }

    public int getDeviceId() {
        return deviceId;
    }

    private void close() {
        try {
            socket.close();
        } catch (IOException ignored) {
        }
    }

    public synchronized void send(Event event) throws IOException {
        out.writeObject(event);
        out.flush();
        out.reset();
    }
}
