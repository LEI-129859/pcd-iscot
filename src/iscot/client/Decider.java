package iscot.client;

import java.io.IOException;
import iscot.enums.Areas;
import iscot.enums.Type;
public class Decider {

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

        try {
            while (true) {
                Object recebido = ligacao.getIn().readObject();   // bloqueia até chegar algo
                System.out.println("Decisor recebeu: " + recebido);
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Ligação ao servidor terminou");
        } finally {
            ligacao.close();
        }
    }
}
