package iscot.client;

import iscot.client.gui.LightIcon;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.order.AreaLightingOrderEvent;
import iscot.events.order.HighLevelOrderEvent;
import java.io.IOException;

public class Lamp extends ActuatorWindow {

    private final LightIcon icone;
    private boolean ligada = false;   // estado atual (só mexe nele a thread que lê do servidor)

    public Lamp(Areas area) {
        this(area, new LightIcon());
    }

    private Lamp(Areas area, LightIcon icone) {
        super("Lâmpada", area, icone);
        this.icone = icone;
    }

    @Override
    protected void apply(HighLevelOrderEvent event) {
        if (event instanceof AreaLightingOrderEvent) {
            AreaLightingOrderEvent o = (AreaLightingOrderEvent) event;
            if (ligada == o.isActive()) {
                return;
            }
            ligada = o.isActive();
            icone.setLigada(o.isActive());
            history.log(o.isActive() ? "Lâmpada ligada" : "Lâmpada desligada");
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

        Lamp lampada = new Lamp(area);
        lampada.mostrar();
        lampada.ouvirServidor(ligacao);
    }
}
