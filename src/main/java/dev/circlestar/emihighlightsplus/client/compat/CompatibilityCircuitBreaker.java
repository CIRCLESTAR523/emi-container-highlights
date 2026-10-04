package dev.circlestar.emihighlightsplus.client.compat;

import java.lang.reflect.InvocationTargetException;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** One compatibility failure disables that integration for the current client session. */
public final class CompatibilityCircuitBreaker {
    private final Consumer<Throwable> report;
    private volatile boolean failed;

    public CompatibilityCircuitBreaker(Consumer<Throwable> report) {
        this.report = report;
    }

    public boolean available() {
        return !failed;
    }

    public void fail(Throwable failure) {
        // Reflection wraps target exceptions. JVM shutdown/resource errors must still propagate.
        Throwable cause = failure;
        while ((cause instanceof InvocationTargetException || cause instanceof ExceptionInInitializerError)
                && cause.getCause() != null) {
            cause = cause.getCause();
        }
        if (cause instanceof VirtualMachineError fatal) throw fatal;
        if (cause instanceof ThreadDeath fatal) throw fatal;
        synchronized (this) {
            if (failed) return;
            failed = true;
        }
        report.accept(failure);
    }

    /** Use only for EH's classification, never for the target Mod's original comparator. */
    public <T> boolean classify(Predicate<T> predicate, T entry) {
        if (!available()) return false;
        try {
            return predicate.test(entry);
        } catch (RuntimeException | LinkageError failure) {
            fail(failure);
            return false;
        }
    }
}
