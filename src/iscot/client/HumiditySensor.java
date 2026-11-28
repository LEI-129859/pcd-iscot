package iscot.client;

import iscot.events.sensor.HumiditySensorEvent;

import java.awt.BorderLayout;
import java.io.IOException;
import javax.swing.JFrame;
import javax.swing.JPanel;

import iscot.client.gui.LightIcon;
import iscot.client.gui.SensorControl;
import iscot.enums.Areas;
import iscot.enums.Type;

public class HumiditySensor {

    /**
     *
     * @param server    address and port
     * @param roomName: string
     * @throws IOException
     * @throws UnknownHostException
     * @throws NumberFormatException
     * @throws InterruptedException
     */
    public static void main(String[] args) throws NumberFormatException, InterruptedException {
        if (args.length != 3) {
            System.err.println("Invalid arguments!");
        } else {

            Areas area = Areas.valueOf(args[2]);

            ServerConnection ligacao;

            try {
                ligacao = new ServerConnection(args[0], Integer.parseInt(args[1]), Type.SENSOR, area);

            } catch (IOException e) {
                System.err.println("Não consegui ligar ao servidor: " + e.getMessage());
                return;
            }

            System.out.println("Ligado ao servidor com o id " + ligacao.getDeviceId());

            JFrame janela = new JFrame("Humidade em " + area);
            janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);


            // Criar os componentes gráficos
            JPanel painel = new JPanel();
            painel.setLayout(new BorderLayout());
            SensorControl sensorControl = new SensorControl("_", "Humidade - " + area, "%",
                    0, 100, 1, 50,
                    valor -> {
                        try {
                            ligacao.send(new HumiditySensorEvent(area, valor));
                        } catch (IOException e) {
                            System.err.println("Não consegui enviar o evento: " + e.getMessage());
                        }
                    });
            painel.add(sensorControl, BorderLayout.CENTER);
            janela.setContentPane(painel);
            janela.setLocation(600, 400);
            janela.setMinimumSize(janela.getSize());
            janela.pack();
            janela.setVisible(true);

        }
    }

}
