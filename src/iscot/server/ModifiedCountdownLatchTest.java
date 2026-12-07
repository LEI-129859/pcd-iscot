package iscot.server;

public class ModifiedCountdownLatchTest {

    public static void main(String[] args) throws InterruptedException {
        ModifiedCountdownLatch latch = new ModifiedCountdownLatch(3);
        long inicio = System.currentTimeMillis();

        Thread t1 = new Thread(() -> {
            try {
                Thread.sleep(200);
                latch.countdown();

                System.out.println("t1: countdown feito");

            }  catch (InterruptedException e) {
                System.out.println("t1 foi interrompida");
            }
        });
        t1.start();

        Thread t2 = new Thread(() -> {
            try {
                Thread.sleep(400);
                latch.countdown();

                System.out.println("t2: countdown feito");

            }  catch (InterruptedException e) {
                System.out.println("t2 foi interrompida");
            }
        });
        t2.start();

        Thread t3 = new Thread(() -> {
            try {
                Thread.sleep(600);
                latch.countdown();

                System.out.println("t3: countdown feito");

            }  catch (InterruptedException e) {
                System.out.println("t3 foi interrompida");
            }
        });
        t3.start();

        latch.await(10000);
        long passou = System.currentTimeMillis() - inicio;
        System.out.println("Teste 1: O await acordou ao fim de " + passou + " ms");

        long inicio2 = System.currentTimeMillis();
        ModifiedCountdownLatch latch2 = new ModifiedCountdownLatch(3);
        latch2.await(1000);
        long passou2 = System.currentTimeMillis() - inicio2;
        System.out.println("Teste 2: O await acordou ao fim de " + passou2 + " ms");
    }
}
