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

/** Ligação de um cliente (sensor, decisor ou atuador) ao servidor, usada por todos os clientes. */
public class ServerConnection {

    private final Socket socket;
    private final ObjectOutputStream saida;
    private final ObjectInputStream entrada;
    private final int idDispositivo;

    /** Liga-se ao servidor e regista-se; lança IOException se o servidor recusar. */
    public ServerConnection(String endereco, int porto, Type tipo, Areas area) throws IOException {
        socket = new Socket(endereco, porto);
        saida = new ObjectOutputStream(socket.getOutputStream());
        saida.flush();
        entrada = new ObjectInputStream(socket.getInputStream());

        saida.writeObject(new RegistrationEvent(tipo, area));
        saida.flush();
        try {
            RegistrationReply resposta = (RegistrationReply) entrada.readObject();
            if (!resposta.isAceite()) {
                socket.close();
                throw new IOException("Servidor recusou a ligação: " + resposta.getMensagem());
            }
            idDispositivo = resposta.getIdDispositivo();
        } catch (ClassNotFoundException e) {
            throw new IOException(e);
        }
    }

    public int getIdDispositivo() {
        return idDispositivo;
    }

    public synchronized void enviar(Event evento) throws IOException {
        saida.writeObject(evento);
        saida.flush();
    }

    /** Diz ao servidor que este cliente consumiu o evento (countdown no latch do servidor). */
    public synchronized void confirmar(Event evento) throws IOException {
        saida.writeObject(new ConsumptionAck(evento.getId()));
        saida.flush();
    }

    public ObjectInputStream getEntrada() {
        return entrada;
    }

    public void fechar() {
        try {
            socket.close();
        } catch (IOException ignored) {
        }
    }

    /** Põe a janela num sítio diferente para cada cliente (pelo id), para não abrirem umas por cima das outras. */
    public void posicionar(JFrame janela) {
        int i = idDispositivo - 1;
        int coluna = i % 6;
        int linha = (i / 6) % 3;
        janela.setLocation(20 + coluna * 280, 20 + linha * 300);
    }

    /** Thread que fica a ler do servidor só para perceber quando a ligação cai (usada pelos sensores). */
    public void vigiarServidor(Runnable quandoCair) {
        Thread vigia = new Thread(() -> {
            try {
                while (true) {
                    entrada.readObject();
                }
            } catch (IOException | ClassNotFoundException e) {
                fechar();
                quandoCair.run();
            }
        });
        vigia.start();
    }

    /** Ao fechar a janela, fecha também a ligação: o servidor vê o cliente a desligar-se. */
    public void fecharComJanela(JFrame janela) {
        janela.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                fechar();
            }
        });
    }

    /** Para os sensores: fecha a ligação com a janela e, se o servidor cair, avisa e fecha a janela. */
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
