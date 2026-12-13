package iscot.client;

import iscot.client.gui.IrrigationIcon;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.order.AreaIrrigationOrderEvent;
import iscot.events.order.HighLevelOrderEvent;
import java.io.IOException;

/** Rega: liga ou desliga com as ordens de irrigação da sua área. */
public class Irrigation extends ActuatorWindow {

    private final IrrigationIcon icone;
    private boolean ligada = false;   // só mexe nisto a thread que lê do servidor

    public Irrigation(Areas area) {
        this(area, new IrrigationIcon());
    }

    private Irrigation(Areas area, IrrigationIcon icone) {
        super("Rega", area, icone);
        this.icone = icone;
    }

    @Override
    protected void aplicar(HighLevelOrderEvent evento) {
        if (evento instanceof AreaIrrigationOrderEvent) {
            AreaIrrigationOrderEvent ordem = (AreaIrrigationOrderEvent) evento;
            if (ligada == ordem.isAtivo()) {
                return; // já está no estado pedido: não regista nada
            }
            ligada = ordem.isAtivo();
            icone.setAtiva(ligada);
            historico.registar(ligada ? "Rega ligada" : "Rega desligada");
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

        Irrigation rega = new Irrigation(area);
        rega.mostrar();
        rega.ouvirServidor(ligacao);
    }
}
