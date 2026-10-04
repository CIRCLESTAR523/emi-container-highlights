package dev.circlestar.emihighlightsplus.client.projecteforge;

import dev.circlestar.emihighlightsplus.EmiHighlightsPlus;
import dev.circlestar.emihighlightsplus.client.ClientHighlightHandler;
import dev.circlestar.emihighlightsplus.client.HighlightRenderer;
import dev.circlestar.emihighlightsplus.client.adapter.AdapterRegistry;
import dev.circlestar.emihighlightsplus.client.emi.EmiRequiredIngredientProvider;
import dev.circlestar.emihighlightsplus.client.compat.OptionalCompatGuard;
import net.minecraftforge.common.MinecraftForge;

public final class ProjectEClientCompat {
    private ProjectEClientCompat() {
    }

    public static void initialize() {
        ProjectECompatState.register(ProjectETransmutationAdapter::isTransmutationScreen);
        ProjectEForgePriorityController.initialize();
        AdapterRegistry adapters = new AdapterRegistry();
        adapters.register(new ProjectETransmutationAdapter());
        ClientHighlightHandler handler = new ClientHighlightHandler(
                new EmiRequiredIngredientProvider(), adapters, new HighlightRenderer());
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.client.event.ContainerScreenEvent.Render.Foreground event) -> {
            if (!OptionalCompatGuard.PROJECT_E.available()) return;
            try {
                handler.onContainerForeground(event);
            } catch (RuntimeException | LinkageError failure) {
                OptionalCompatGuard.PROJECT_E.fail(failure);
            }
        });
        EmiHighlightsPlus.LOGGER.info("ProjectE PE1.0.1 Transmutation Table and Tablet highlights initialized");
    }
}
