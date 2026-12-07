package iscot.server;

public class ModifiedCountdownLatch {

    private int count;

    public ModifiedCountdownLatch(int count) {
        this.count = count;
    }

    public synchronized void countdown() {
        if (count > 0) {
            count--;
        }
        if (count == 0) {
            notifyAll();
        }
    }

    public synchronized void await(int waitPeriod) throws InterruptedException {
        long limite = System.currentTimeMillis() + waitPeriod;
        long falta = waitPeriod;

        while(count > 0 && falta > 0) {
            wait(falta);
            falta = limite - System.currentTimeMillis();
        }
    }
}
