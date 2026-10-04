package dev.circlestar.emihighlightsplus.client;

import dev.circlestar.emihighlightsplus.EmiHighlightsPlus;
import dev.circlestar.emihighlightsplus.client.emi.EmiRequiredIngredientProvider;
import dev.circlestar.emihighlightsplus.client.projecteforge.ProjectEClientCompat;
import dev.circlestar.emihighlightsplus.client.compat.OptionalCompatGuard;
import net.minecraftforge.fml.ModList;

public final class ClientBootstrap {
    private ClientBootstrap() {
    }

    public static void initialize() {
        ModList modList = ModList.get();
        if (!modList.isLoaded("emi")) {
            EmiHighlightsPlus.LOGGER.warn("EMI is not loaded; client compatibility will not be registered");
            return;
        }

        if (modList.isLoaded("sophisticatedcore")) {
            boolean storageLoaded = modList.isLoaded("sophisticatedstorage");
            boolean backpacksLoaded = modList.isLoaded("sophisticatedbackpacks");
            if (storageLoaded || backpacksLoaded) {
                SophisticatedStorageClientCompat.initialize(
                        storageLoaded, backpacksLoaded,
                        new EmiRequiredIngredientProvider(), new HighlightRenderer());
                EmiHighlightsPlus.LOGGER.info("Forge 1.20.1 Sophisticated compatibility initialized");
            }
        } else {
            EmiHighlightsPlus.LOGGER.info("Sophisticated Core is not loaded; Sophisticated adapters will not be registered");
        }
        modList.getModContainerById("projecte").ifPresent(container -> {
            String version = container.getModInfo().getVersion().toString();
            if ("1.0.1".equals(version)) {
                try {
                    ProjectEClientCompat.initialize();
                } catch (RuntimeException | LinkageError failure) {
                    OptionalCompatGuard.PROJECT_E.fail(failure);
                }
            } else {
                EmiHighlightsPlus.LOGGER.warn("ProjectE {} is not the validated PE1.0.1; transmutation compatibility is disabled", version);
            }
        });
    }
}
