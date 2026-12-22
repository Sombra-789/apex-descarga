package com.apexvisualstudio.descarga;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public final class EngineLockTest {
    private static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        EngineLock lock = new EngineLock();
        CountDownLatch downloading = new CountDownLatch(1);
        CountDownLatch finish = new CountDownLatch(1);
        Thread download = new Thread(() -> {
            try { lock.use(() -> { downloading.countDown(); finish.await(); return null; }); }
            catch (Exception ex) { throw new RuntimeException(ex); }
        });
        download.setDaemon(true);
        download.start();
        check(downloading.await(2, TimeUnit.SECONDS), "la descarga no empezó");

        CountDownLatch analyzed = new CountDownLatch(1);
        Thread analyze = new Thread(() -> {
            try { lock.use(() -> { analyzed.countDown(); return null; }); }
            catch (Exception ex) { throw new RuntimeException(ex); }
        });
        analyze.setDaemon(true);
        analyze.start();
        check(analyzed.await(2, TimeUnit.SECONDS), "analizar quedó bloqueado por la descarga");

        try {
            lock.update(() -> "x");
            check(false, "actualizó el motor con una descarga activa");
        } catch (EngineLock.BusyException expected) { }

        finish.countDown();
        download.join(2000);
        check("x".equals(lock.update(() -> "x")), "no actualizó con el motor libre");

        check(!QueuePolicy.shouldRestart(true, true, true), "bucle: reinicia tras fallo del motor");
        check(QueuePolicy.shouldRestart(false, true, true), "no continúa la cola");
        check(!QueuePolicy.shouldRestart(false, false, true), "reinicia sin trabajos");
        check(!QueuePolicy.shouldRestart(false, true, false), "reinicia sin red permitida");
        System.out.println("EngineLockTest OK");
    }
}
