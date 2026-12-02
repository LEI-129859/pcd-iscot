package iscot.client;

import java.io.IOException;

import iscot.enums.AirConditioningMode;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.order.*;
import iscot.events.sensor.*;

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
        HighLevelOrderEvent ordem = decidir(evento);
        if (ordem != null) {
            System.out.println("  -> decidi: " + ordem);   // no t18 isto passa a ser ligacao.send(ordem)
        }
    }

    private HighLevelOrderEvent decidir(SensorEvent evento) {
        double valor = evento.getValue();

        if (evento instanceof LightSensorEvent) {
            if (valor < 500) {
                return new AreaLightingOrderEvent(area, true, 100);    // escuro: acende
            }
            return new AreaLightingOrderEvent(area, false, 0);         // claro: apaga
        }

        if (evento instanceof TemperatureSensorEvent) {
            if (valor > 26) {
                return new AreaTemperatureOrderEvent(area, AirConditioningMode.Frio, 22);
            }
            if (valor < 18) {
                return new AreaTemperatureOrderEvent(area, AirConditioningMode.Aquecimento, 22);
            }
            return new AreaTemperatureOrderEvent(area, AirConditioningMode.Desligado, 22);  // tem de estar entre 16 e 30
        }

        if (evento instanceof GroundMoistureSensorEvent) {
            if (valor < 30) {
                return new AreaIrrigationOrderEvent(area, true, 1, 15);   // solo seco: rega zona 1, 15 min
            }
            return new AreaIrrigationOrderEvent(area, false, 1, 0);
        }

        if (evento instanceof HumiditySensorEvent) {
            return new AreaVentilationOrderEvent(area, valor > 70);       // húmido: liga; senão desliga
        }

        return null;   // tipo de sensor desconhecido: não há ordem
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
