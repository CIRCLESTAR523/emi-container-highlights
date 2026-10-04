package dev.circlestar.emihighlightsplus.client.emi;

import dev.circlestar.emihighlightsplus.EmiHighlightsPlus;
import dev.circlestar.emihighlightsplus.config.ClientConfig;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;

@EmiEntrypoint
public final class EmiHighlightsPlusPlugin implements EmiPlugin {
    @Override
    public void register(EmiRegistry registry) {
        if (!ClientConfig.ENABLED.get()) {
            return;
        }
        EmiHighlightsPlus.LOGGER.info("Registered EMI Highlights Plus Forge 1.20.1 plugin");
    }
}
