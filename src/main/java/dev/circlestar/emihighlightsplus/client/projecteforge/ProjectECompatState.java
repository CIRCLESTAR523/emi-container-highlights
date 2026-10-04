package dev.circlestar.emihighlightsplus.client.projecteforge;

import dev.circlestar.emihighlightsplus.config.ClientConfig;
import dev.circlestar.emihighlightsplus.client.compat.OptionalCompatGuard;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

import java.util.function.Predicate;

/** Keeps the shared EMI progress hook free of optional ProjectE class references. */
public final class ProjectECompatState {
    private static Predicate<AbstractContainerScreen<?>> supported = screen -> false;

    private ProjectECompatState() {
    }

    public static void register(Predicate<AbstractContainerScreen<?>> screenPredicate) {
        supported = screenPredicate;
    }

    public static boolean isSupported(AbstractContainerScreen<?> screen) {
        return screen != null && OptionalCompatGuard.PROJECT_E.available() && ClientConfig.ENABLED.get()
                && ClientConfig.PROJECT_E_ENABLED.get()
                && OptionalCompatGuard.PROJECT_E.classify(supported, screen);
    }
}
