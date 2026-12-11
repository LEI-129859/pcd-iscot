package iscot.client;

import iscot.client.gui.ActionHistory;
import iscot.enums.Areas;
import iscot.events.order.HighLevelOrderEvent;
import java.awt.BorderLayout;
import java.io.IOException;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * Base dos atuadores: janela com o ícone e o histórico, e a thread que lê as ordens
 * do servidor. Cada atuador só tem de dizer, em aplicar(), o que faz com cada ordem.
 */
public abstract class ActuatorWindow implements Actuator {

    protected final Areas area;
    protected final ActionHistory historico = new ActionHistory();
    private final JFrame janela;

    protected ActuatorWindow(String titulo, Areas area, JComponent icone) {
        this.area = area;
        janela = new JFrame(titulo + " em " + area);
        janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        JPanel painel = new JPanel(new BorderLayout());
        painel.add(icone, BorderLayout.CENTER);
        painel.add(historico, BorderLayout.SOUTH);
        janela.setContentPane(painel);
        janela.pack();
        janela.setMinimumSize(janela.getSize());
    }

    public void mostrar() {
        janela.setVisible(true);
    }

    @Override
    public final void receber(HighLevelOrderEvent evento) {
        if (evento.getArea() != area) {
            return;
        }
        aplicar(evento);
    }

    public void ouvirServidor(ServerConnection ligacao) {
        ligacao.fecharComJanela(janela);
        ligacao.posicionar(janela);

        Thread leitor = new Thread(() -> {
            try {
                while (true) {
                    Object recebido = ligacao.getEntrada().readObject();
                    if (recebido instanceof HighLevelOrderEvent) {
                        receber((HighLevelOrderEvent) recebido);
                        ligacao.confirmar((HighLevelOrderEvent) recebido);   // confirma sempre, senão o servidor fica à espera
                    }
                }
            } catch (IOException | ClassNotFoundException e) {
                System.out.println("Ligação ao servidor terminou");
            } finally {
                ligacao.fechar();
            }
        });
        leitor.start();
    }

    /** Muda o estado do dispositivo conforme a ordem (só é chamado pela thread que lê do servidor). */
    protected abstract void aplicar(HighLevelOrderEvent evento);
}
