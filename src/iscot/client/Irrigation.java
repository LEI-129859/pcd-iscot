package iscot.client;

import iscot.client.gui.IrrigationIcon;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.order.AreaIrrigationOrderEvent;
import iscot.events.order.HighLevelOrderEvent;
import java.io.IOException;

public class Irrigation extends ActuatorWindow {

    private final IrrigationIcon icone;
    private boolean ligada = false;

    public Irrigation(Areas area) {
        this(area, new IrrigationIcon());
    }

    private Irrigation(Areas area, IrrigationIcon icone) {
        super("Rega", area, icone);
        this.icone = icone;
    }

    @Override
    protected void apply(HighLevelOrderEvent event) {
        if (event instanceof AreaIrrigationOrderEvent) {
            AreaIrrigationOrderEvent o = (AreaIrrigationOrderEvent) event;
            if (ligada == o.isActive()) {
                return;
            }
			ligada = o.isActive();
            icone.setAtiva(o.isActive());
            history.log(o.isActive() ? "Rega ligada" : "Rega desligada");
        }
    }

    public static void main(String[] args) throws InterruptedException {
        if (args.length != 3) {
            System.err.println("Invalid arguments!");
            return;
        }
        Areas area = Areas.valueOf(args[2]);

        // liga ao servidor e regista-se como atuador
        ServerConnection ligacao;
        try {
            ligacao = new ServerConnection(args[0], Integer.parseInt(args[1]), Type.ACTUATOR, area);
        } catch (IOException e) {
            System.err.println("Não consegui ligar ao servidor: " + e.getMessage());
            return;
        }
        System.out.println("Ligado ao servidor com o id " + ligacao.getDeviceId());

        Irrigation r = new Irrigation(area);
        r.mostrar();
        r.ouvirServidor(ligacao);
    }
}
