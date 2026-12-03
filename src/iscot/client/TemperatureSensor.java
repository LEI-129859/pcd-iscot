package iscot.client;

import java.awt.BorderLayout;
import java.io.IOException;
import javax.swing.*;

import iscot.client.gui.SensorControl;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.sensor.LightSensorEvent;
import iscot.events.sensor.TemperatureSensorEvent;

public class TemperatureSensor {

    public static void main(String[] args) {
        if (args.length != 3) {
            System.err.println("Invalid arguments!");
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

        System.out.println("Ligação ao servidor com id: " + ligacao.getDeviceId());

        JFrame janela = new JFrame("Temperatura em " + area);
        janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel painel = new JPanel(new BorderLayout());
        SensorControl sensorControl = new SensorControl("º", "Temperatura - " + area, "ºC",
                0, 40, 0.5, 20,
                valor -> {
                    TemperatureSensorEvent evento = new TemperatureSensorEvent(area, valor);
                    System.out.println(evento);
                    try {
                        ligacao.send(evento);
                    } catch (IOException e) {
                        System.err.println("Perdi a ligação ao servidor: " + e.getMessage());
                    }
                });
        painel.add(sensorControl, BorderLayout.CENTER);
        janela.setContentPane(painel);
        janela.setLocation(600, 400);
        janela.pack();
        janela.setMinimumSize(janela.getSize());
        janela.setVisible(true);

        Runnable avisarEFechar = () -> {
            JOptionPane.showMessageDialog(janela,
                    "Perdi a ligação ao servidor.\nO sensor vai fechar.",
                    "Servidor em baixo", JOptionPane.ERROR_MESSAGE);
            janela.dispose();
        };

        Runnable quandoCair = () -> SwingUtilities.invokeLater(avisarEFechar);

        ligacao.vigiarServidor(quandoCair);
    }
}