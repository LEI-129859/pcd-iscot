package iscot.client;

import iscot.client.gui.ACIcon;
import iscot.enums.AirConditioningMode;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.order.AreaTemperatureOrderEvent;
import iscot.events.order.AreaVentilationOrderEvent;
import iscot.events.order.HighLevelOrderEvent;
import java.io.IOException;

/**
 * Ar condicionado: junta as ordens de temperatura (frio/aquecimento) e de ventilação
 * (humidade) num só modo, e só regista no histórico quando o modo muda.
 */
public class AirConditioner extends ActuatorWindow {

    private final ACIcon icone;

    // o que cada tipo de ordem pediu (só mexe nisto a thread que lê do servidor)
    private AirConditioningMode pedidoTemperatura = AirConditioningMode.Desligado; // Frio, Aquecimento ou Desligado
    private boolean pedidoVentilacao = false;
    private AirConditioningMode modoAtual = AirConditioningMode.Desligado;

    public AirConditioner(Areas area) {
        this(area, new ACIcon());
    }

    private AirConditioner(Areas area, ACIcon icone) {
        super("Ar condicionado", area, icone);
        this.icone = icone;
    }

    @Override
    protected void aplicar(HighLevelOrderEvent evento) {
        if (evento instanceof AreaTemperatureOrderEvent) {
            pedidoTemperatura = ((AreaTemperatureOrderEvent) evento).getModo();
        } else if (evento instanceof AreaVentilationOrderEvent) {
            pedidoVentilacao = ((AreaVentilationOrderEvent) evento).isAtivo();
        } else {
            return; // ordem que não é para o ar condicionado
        }

        AirConditioningMode novo = calcularModo();
        if (novo == modoAtual) {
            return; // nada mudou: não mexe no ícone nem no histórico
        }
        modoAtual = novo;
        icone.setModo(novo);
        if (novo == AirConditioningMode.Desligado) {
            historico.registar("Ar condicionado desligado");
        } else {
            historico.registar("Ar condicionado em " + novo);
        }
    }

    /** Frio/Aquecimento têm prioridade; senão ventila se a humidade o pedir; senão desliga. */
    private AirConditioningMode calcularModo() {
        if (pedidoTemperatura == AirConditioningMode.Frio || pedidoTemperatura == AirConditioningMode.Aquecimento) {
            return pedidoTemperatura;
        }
        if (pedidoVentilacao) {
            return AirConditioningMode.Ventilação;
        }
        return AirConditioningMode.Desligado;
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

        AirConditioner arCondicionado = new AirConditioner(area);
        arCondicionado.mostrar();
        arCondicionado.ouvirServidor(ligacao);
    }
}
