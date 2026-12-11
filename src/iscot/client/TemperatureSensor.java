package iscot.client;

import iscot.client.gui.SensorControl;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.sensor.TemperatureSensorEvent;
import java.awt.BorderLayout;
import java.io.IOException;
import javax.swing.*;

/** Sensor de temperatura: cada vez que o slider é largado, envia a leitura ao servidor. */
public class TemperatureSensor {

    public static void main(String[] args) {
        if (args.length != 3) {
            System.err.println("Argumentos inválidos!");
            return;
        }
        Areas area = Areas.valueOf(args[2]);

        ServerConnection ligacao;
        try {
            ligacao = new ServerConnection(args[0], Integer.parseInt(args[1]), Type.SENSOR, area);
        } catch (IOException e) {
            System.err.println("Não consegui ligar ao servidor: " + e.getMessage());
            return;
        }
        System.out.println("Ligado ao servidor com o id " + ligacao.getIdDispositivo());

        JFrame janela = new JFrame("Temperatura em " + area);
        janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Criar os componentes gráficos
        JPanel painel = new JPanel(new BorderLayout());
        SensorControl sensorControl = new SensorControl("º", "Temperatura - " + area, "ºC",
                0, 40, 0.5, 20,
                valor -> {
                    TemperatureSensorEvent evento = new TemperatureSensorEvent(area, valor);
                    System.out.println(evento);
                    try {
                        ligacao.enviar(evento);
                    } catch (IOException e) {
                        System.err.println("Perdi a ligação ao servidor: " + e.getMessage());
                    }
                });
        painel.add(sensorControl, BorderLayout.CENTER);
        janela.setContentPane(painel);
        ligacao.posicionar(janela);
        janela.pack();
        janela.setMinimumSize(janela.getSize());
        janela.setVisible(true);

        ligacao.ligarAJanela(janela);
    }
}
