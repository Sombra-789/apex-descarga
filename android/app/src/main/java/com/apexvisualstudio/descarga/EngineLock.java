package com.apexvisualstudio.descarga;

import java.util.concurrent.Callable;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/** Downloads and analysis share the engine; replacing it needs it idle. */
public final class EngineLock {
    public static final class BusyException extends Exception {
        BusyException() { super("Espera a que termine la descarga o el análisis en curso."); }
    }

    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();

    public <T> T use(Callable<T> work) throws Exception {
        lock.readLock().lock();
        try { return work.call(); }
        finally { lock.readLock().unlock(); }
    }

    /** Never waits: a queued writer would stall every later analysis. */
    public <T> T update(Callable<T> work) throws Exception {
        if (!lock.writeLock().tryLock()) throw new BusyException();
        try { return work.call(); }
        finally { lock.writeLock().unlock(); }
    }
}
