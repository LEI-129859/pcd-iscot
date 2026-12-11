package iscot.server;

/**
 * CountDownLatch feito pelo grupo, com a API pedida no enunciado.
 * O await acorda quando a contagem chega a 0 ou quando passa o tempo dado (em ms).
 */
public class ModifiedCountdownLatch {

    private int contagem;

    public ModifiedCountdownLatch(int count) {
        this.contagem = count;
    }

    public synchronized void countdown() {
        if (contagem > 0) {
            contagem--;
        }
        if (contagem == 0) {
            notifyAll();
        }
    }

    public synchronized void await(int waitPeriod) throws InterruptedException {
        long limite = System.currentTimeMillis() + waitPeriod;
        long falta = waitPeriod;

        // o while protege contra acordares falsos: volta a esperar o tempo que ainda falta
        while (contagem > 0 && falta > 0) {
            wait(falta);
            falta = limite - System.currentTimeMillis();
        }
    }
}
