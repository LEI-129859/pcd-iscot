package iscot.client;

import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.ConsumptionAck;
import iscot.events.Event;
import iscot.events.RegistrationEvent;
import iscot.events.RegistrationReply;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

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

    public int getDeviceId() {
        return deviceId;
    }

    public synchronized void send(Event event) throws IOException {
        out.writeObject(event);
        out.flush();
    }

    /** Diz ao servidor que este cliente consumiu o evento (countdown no latch do servidor). */
    public synchronized void confirmar(Event evento) throws IOException {
        out.writeObject(new ConsumptionAck(evento.getId()));
        out.flush();
    }

    public ObjectInputStream getIn() {
        return in;
    }

    public void close() {
        try {
            socket.close();
        } catch (IOException ignored) {
        }
    }

    // thread para verificar quando é que o servidor cai
    public void vigiarServidor(Runnable quandoCair) {
        Thread vigia = new Thread(() -> {
            try {
                while (true) {
                    in.readObject();
                }
            } catch (IOException | ClassNotFoundException e) {
                close();
                quandoCair.run();
            }
        });
        vigia.start();
    }

    /**
     * Ao fechar a janela, fecha também a ligação: o servidor vê o cliente a
     * desligar-se.
     */
    public void fecharComJanela(JFrame janela) {
        janela.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                close();
            }
        });
    }

    /**
     * Para os sensores: fecha a ligação quando a janela fecha e, se o servidor
     * cair, avisa o utilizador e fecha a janela.
     */
    public void ligarAJanela(JFrame janela) {
        fecharComJanela(janela);
        vigiarServidor(() -> SwingUtilities.invokeLater(() -> {
            if (!janela.isDisplayable()) {
                return; // fui eu que fechei a janela: não há nada a avisar
            }
            JOptionPane.showMessageDialog(janela,
                    "Perdi a ligação ao servidor.\nO sensor vai fechar.",
                    "Servidor em baixo", JOptionPane.ERROR_MESSAGE);
            janela.dispose();
        }));
    }

}
