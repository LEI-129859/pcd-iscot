package iscot.client;

import java.io.IOException;

import iscot.enums.AirConditioningMode;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.order.*;
import iscot.events.sensor.*;

/** Decisor de uma área: recebe as leituras dos sensores e envia ordens aos atuadores. */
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
                while (true) {
                    Object recebido = ligacao.getEntrada().readObject();
                    if (recebido instanceof SensorEvent) {
                        SensorEvent evento = (SensorEvent) recebido;
                        if (evento.getArea() == area) {
                            processarEvento(evento);
                        }
                        ligacao.confirmar(evento);   // confirma sempre, senão o servidor fica à espera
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

    private void processarEvento(SensorEvent evento) {
        System.out.println("Decisor de " + area + " recebeu: " + evento);
        HighLevelOrderEvent ordem = decidir(evento);
        if (ordem != null) {
            try {
                ligacao.enviar(ordem);
                System.out.println("  -> decidi: " + ordem);
            } catch (IOException e) {
                System.err.println("Não consegui enviar a ordem: " + e.getMessage());
            }
        }
    }

    /** Regras de automação: transforma uma leitura numa ordem de alto nível. */
    private HighLevelOrderEvent decidir(SensorEvent evento) {
        double valor = evento.getValor();

        if (evento instanceof LightSensorEvent) {
            return new AreaLightingOrderEvent(area, valor < 500);   // escuro: acende; claro: apaga
        }

        if (evento instanceof TemperatureSensorEvent) {
            if (valor > 26) {
                return new AreaTemperatureOrderEvent(area, AirConditioningMode.Frio);
            }
            if (valor < 18) {
                return new AreaTemperatureOrderEvent(area, AirConditioningMode.Aquecimento);
            }
            return new AreaTemperatureOrderEvent(area, AirConditioningMode.Desligado);
        }

        if (evento instanceof GroundMoistureSensorEvent) {
            return new AreaIrrigationOrderEvent(area, valor < 30);  // solo seco: rega até chegar aos 30%
        }

        if (evento instanceof HumiditySensorEvent) {
            return new AreaVentilationOrderEvent(area, valor > 70); // ar húmido: liga a ventilação
        }

        return null;   // tipo de sensor desconhecido: não há ordem
    }

    public static void main(String[] args) {
        if (args.length != 3) {
            System.err.println("Argumentos inválidos!");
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
        System.out.println("Decisor ligado ao servidor com o id " + ligacao.getIdDispositivo());

        Decider decisor = new Decider(area, ligacao);
        decisor.ouvirServidor();
    }
}
