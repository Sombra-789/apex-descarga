package com.apexvisualstudio.descarga;

/** Pure queue decisions, testable without Android. */
public final class QueuePolicy {
    private QueuePolicy() {}

    /** A failed engine must not restart the drain: it would fail again forever. */
    public static boolean shouldRestart(boolean engineFailed, boolean hasPending, boolean canStart) {
        return !engineFailed && hasPending && canStart;
    }
}
