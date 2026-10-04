package dev.circlestar.emihighlightsplus.client.compat;

import dev.circlestar.emihighlightsplus.EmiHighlightsPlus;
import java.util.function.Predicate;

/** Contains no optional-Mod types, so the failure gate is safe on EMI-only clients. */
public enum OptionalCompatGuard {
    AE2("AE2"), RS("Refined Storage"), PROJECT_E("ProjectE");

    private final CompatibilityCircuitBreaker breaker;

    OptionalCompatGuard(String name) {
        breaker = new CompatibilityCircuitBreaker(failure -> EmiHighlightsPlus.LOGGER.warn(
                "{} compatibility failed; EH integration disabled until Minecraft restarts", name, failure));
    }

    public boolean available() { return breaker.available(); }
    public void fail(Throwable failure) { breaker.fail(failure); }
    public <T> boolean classify(Predicate<T> predicate, T entry) { return breaker.classify(predicate, entry); }
}
