package iscot.client;

import java.io.IOException;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.order.HighLevelOrderEvent;
import iscot.events.sensor.SensorEvent;

public class Decider {

    private final Areas area;
    private final ServerConnection ligacao;

    public Decider(Areas area, ServerConnection ligacao) {
        this.area = area;
        this.ligacao = ligacao;
    }

    public void ouvirServidor() {
        Thread leitor = new Thread(() -> {
            try {
                while(true) {
                    Object recebido = ligacao.getIn(). readObject();
                    if(recebido instanceof SensorEvent) {
                        SensorEvent evento = (SensorEvent) recebido;
                        if (evento.getArea() == area) {
                            processarEvento(evento);
                        }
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

    private void processarEvento(SensorEvent evento) {
        System.out.println("Decisor de " + area + " recebeu: " + evento);
    }

    public static void main(String[] args) {
        if (args.length != 3) {
            System.err.println("Invalid arguments!");
            return;
        }
        Areas area = Areas.valueOf(args[2]);

        ServerConnection ligacao;
        try {
            ligacao = new ServerConnection(args[0], Integer.parseInt(args[1]), Type.DECIDER, area);
        } catch (IOException e) {
            System.err.println("Não consegui ligar ao servidor: " + e.getMessage());
            return;
        }
        System.out.println("Decisor ligado ao servidor com o id " + ligacao.getDeviceId());

        Decider decisor = new Decider(area, ligacao);
        decisor.ouvirServidor();
    }

}
