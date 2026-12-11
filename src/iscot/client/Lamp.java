package iscot.client;

import iscot.client.gui.LightIcon;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.order.AreaLightingOrderEvent;
import iscot.events.order.HighLevelOrderEvent;
import java.io.IOException;

/** Lâmpada: acende ou apaga com as ordens de iluminação da sua área. */
public class Lamp extends ActuatorWindow {

    private final LightIcon icone;
    private boolean ligada = false;   // só mexe nisto a thread que lê do servidor

    public Lamp(Areas area) {
        this(area, new LightIcon());
    }

    private Lamp(Areas area, LightIcon icone) {
        super("Lâmpada", area, icone);
        this.icone = icone;
    }

    @Override
    protected void aplicar(HighLevelOrderEvent evento) {
        if (evento instanceof AreaLightingOrderEvent) {
            AreaLightingOrderEvent ordem = (AreaLightingOrderEvent) evento;
            if (ligada == ordem.isAtivo()) {
                return; // já está no estado pedido: não regista nada
            }
            ligada = ordem.isAtivo();
            icone.setLigada(ligada);
            historico.registar(ligada ? "Lâmpada ligada" : "Lâmpada desligada");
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

        Lamp lampada = new Lamp(area);
        lampada.mostrar();
        lampada.ouvirServidor(ligacao);
    }
}
