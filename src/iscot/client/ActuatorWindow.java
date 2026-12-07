package iscot.client;

import iscot.client.gui.ActionHistory;
import iscot.enums.Areas;
import iscot.events.order.HighLevelOrderEvent;
import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;

public abstract class ActuatorWindow implements Actuator {

    protected final Areas area;
    protected final ActionHistory history = new ActionHistory();
    private final JFrame janela;

    protected ActuatorWindow(String titulo, Areas area, JComponent icone) {
        this.area = area;
        janela = new JFrame(titulo + " em " + area);
        janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        JPanel painel = new JPanel(new BorderLayout());
        painel.add(icone, BorderLayout.CENTER);
        painel.add(history, BorderLayout.SOUTH);
        janela.setContentPane(painel);
        janela.pack();
        janela.setMinimumSize(janela.getSize());
    }

    public void setPosicao(int x, int y) {
        janela.setLocation(x, y);
    }

    public void mostrar() {
        janela.setVisible(true);
    }

    @Override
    public final void receive(HighLevelOrderEvent event) {
        if (event.getArea() != area) {
            return;
        }
        apply(event);
    }

    public void ouvirServidor(ServerConnection ligacao) {

        // ao fechar a janela, fecha também a ligação: o servidor vê o cliente a desligar-se
        janela.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                ligacao.close();
            }
        });
		
        Thread leitor = new Thread(() -> {
            try {
                while (true) {
                    Object recebido = ligacao.getIn().readObject();
                    if (recebido instanceof HighLevelOrderEvent) {
                        receive((HighLevelOrderEvent) recebido);
                    }
                }
            } catch (IOException | ClassNotFoundException e) {
                System.out.println("Ligação ao servidor terminou");
            } finally {
                ligacao.close();
            }
        });
        leitor.start();
    }

    protected abstract void apply(HighLevelOrderEvent event);
}
