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

/**
 * Thread dedicada a um cliente: faz o registo, recebe os eventos e as confirmações
 * que ele envia, e é por aqui que o Dispatcher lhe entrega os eventos do seu tópico.
 */
public class ClientHandler extends Thread {

    private final Server servidor;
    private final Socket socket;
    private ObjectOutputStream saida;
    private ObjectInputStream entrada;

    private int idDispositivo;
    private Type tipo;
    private Areas area;

    // evento que este cliente ainda tem de confirmar e o latch onde se faz o countdown
    private Event pendente;
    private ModifiedCountdownLatch latchPendente;

    public ClientHandler(Server servidor, Socket socket) {
        this.servidor = servidor;
        this.socket = socket;
    }

    /** Sensores só publicam leituras e decisores só publicam ordens; os atuadores só confirmam. */
    private boolean tipoValido(Event e) {
        if (tipo == Type.SENSOR) {
            return e instanceof SensorEvent;
        }
        if (tipo == Type.DECIDER) {
            return e instanceof HighLevelOrderEvent;
        }
        return false;
    }

    /**
     * Chamado pelo Dispatcher: guarda o evento como pendente e envia-o.
     * O countdown só é feito quando chegar a confirmação do cliente.
     */
    public void entregar(Event e, ModifiedCountdownLatch latch) {
        synchronized (this) {
            // regista antes de enviar, para a confirmação nunca chegar antes do registo
            pendente = e;
            latchPendente = latch;
        }
        try {
            enviar(e);
            System.out.println("Enviado " + e.getClass().getSimpleName() + " ao cliente " + idDispositivo);
        } catch (IOException ex) {
            System.out.println("Falhou o envio ao cliente " + idDispositivo);
            libertarPendente(); // não vai confirmar: não vale a pena esperar por ele
            servidor.removerCliente(this);
            fechar();
        }
    }

    /** Chamado pela thread deste cliente quando ele confirma o consumo de um evento. */
    private synchronized void confirmar(ConsumptionAck confirmacao) {
        if (pendente == null || !pendente.getId().equals(confirmacao.getIdEvento())) {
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
            saida = new ObjectOutputStream(socket.getOutputStream());
            saida.flush();
            entrada = new ObjectInputStream(socket.getInputStream());

            if (!registar()) {
                return; // ligação recusada
            }
            System.out.println("Cliente " + idDispositivo + " ligado: " + tipo + " em " + area);
            servidor.adicionarCliente(this);

            // lê o que o cliente envia até ele se desligar
            while (true) {
                Object recebido = entrada.readObject();
                if (recebido instanceof ConsumptionAck) {
                    confirmar((ConsumptionAck) recebido);
                    continue;
                }
                Event evento = (Event) recebido;
                System.out.println("Recebido do cliente " + idDispositivo + " " + evento);

                if (tipoValido(evento)) {
                    servidor.publicar(tipo, evento);
                } else {
                    System.out.println("Aviso: o cliente " + idDispositivo + " (" + tipo
                            + ") não pode publicar " + evento.getClass().getSimpleName() + ", ignorado");
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Cliente " + (idDispositivo == 0 ? "?" : idDispositivo) + " desligou-se");
        } finally {
            servidor.removerCliente(this);
            libertarPendente();   // se saiu a meio de um evento, o latch não fica à espera dele
            fechar();
        }
    }

    /** Primeira mensagem do cliente: recusa a ligação se o tipo não existir; senão dá-lhe um id único. */
    private boolean registar() throws IOException, ClassNotFoundException {
        Object primeiro = entrada.readObject();
        if (!(primeiro instanceof RegistrationEvent)) {
            saida.writeObject(new RegistrationReply(false, 0, "O primeiro evento tem de ser um RegistrationEvent"));
            saida.flush();
            return false;
        }
        RegistrationEvent registo = (RegistrationEvent) primeiro;
        Type t = registo.getTipoCliente();
        if (t != Type.SENSOR && t != Type.DECIDER && t != Type.ACTUATOR) {
            System.out.println("Ligação recusada: tipo inválido " + t);
            saida.writeObject(new RegistrationReply(false, 0, "Tipo de dispositivo inexistente: " + t));
            saida.flush();
            return false;
        }
        this.tipo = t;
        this.area = registo.getArea();
        this.idDispositivo = servidor.novoIdDispositivo();
        saida.writeObject(new RegistrationReply(true, idDispositivo, "Registado"));
        saida.flush();
        return true;
    }

    public Type getTipo() {
        return tipo;
    }

    public Areas getArea() {
        return area;
    }

    public int getIdDispositivo() {
        return idDispositivo;
    }

    private void fechar() {
        try {
            socket.close();
        } catch (IOException ignored) {
        }
    }

    public synchronized void enviar(Event evento) throws IOException {
        saida.writeObject(evento);
        saida.flush();
        saida.reset();
    }
}
