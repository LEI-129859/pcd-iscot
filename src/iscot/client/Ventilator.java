package iscot.client;

import iscot.client.gui.VentilatorIcon;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.order.AreaVentilationOrderEvent;
import iscot.events.order.HighLevelOrderEvent;
import java.io.IOException;

/** Ventilador: liga ou desliga com as ordens de ventilação da sua área. */
public class Ventilator extends ActuatorWindow {

    private final VentilatorIcon icone;
    private boolean ligado = false;   // só mexe nisto a thread que lê do servidor

    public Ventilator(Areas area) {
        this(area, new VentilatorIcon());
    }

    private Ventilator(Areas area, VentilatorIcon icone) {
        super("Ventilador", area, icone);
        this.icone = icone;
    }

    @Override
    protected void aplicar(HighLevelOrderEvent evento) {
        if (evento instanceof AreaVentilationOrderEvent) {
            AreaVentilationOrderEvent ordem = (AreaVentilationOrderEvent) evento;
            if (ligado == ordem.isAtivo()) {
                return; // já está no estado pedido: não regista nada
            }
            ligado = ordem.isAtivo();
            icone.setLigado(ligado);
            historico.registar(ligado ? "Ventilador ligado" : "Ventilador desligado");
        }
    }

    public static void main(String[] args) {
        if (args.length != 3) {
            System.err.println("Argumentos inválidos!");
            return;
        }
        Areas area = Areas.valueOf(args[2]);

        ServerConnection ligacao;
        try {
            ligacao = new ServerConnection(args[0], Integer.parseInt(args[1]), Type.ACTUATOR, area);
        } catch (IOException e) {
            System.err.println("Não consegui ligar ao servidor: " + e.getMessage());
            return;
        }
        System.out.println("Ligado ao servidor com o id " + ligacao.getIdDispositivo());

        Ventilator ventilador = new Ventilator(area);
        ventilador.mostrar();
        ventilador.ouvirServidor(ligacao);
    }
}
