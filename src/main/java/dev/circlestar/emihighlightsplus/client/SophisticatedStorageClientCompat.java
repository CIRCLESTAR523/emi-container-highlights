package dev.circlestar.emihighlightsplus.client;

import dev.circlestar.emihighlightsplus.EmiHighlightsPlus;
import dev.circlestar.emihighlightsplus.client.adapter.AdapterRegistry;
import dev.circlestar.emihighlightsplus.client.adapter.SophisticatedBackpackAdapter;
import dev.circlestar.emihighlightsplus.client.adapter.SophisticatedStorageAdapter;
import dev.circlestar.emihighlightsplus.client.emi.EmiRequiredIngredientProvider;
import net.minecraftforge.common.MinecraftForge;
import dev.circlestar.emihighlightsplus.client.emi.EmiInventorySourceFilter;
import dev.circlestar.emihighlightsplus.config.ClientConfig;
import dev.emi.emi.api.EmiApi;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;

final class SophisticatedStorageClientCompat {
    private SophisticatedStorageClientCompat() {
    }

    static void initialize(
            boolean storageLoaded,
            boolean backpacksLoaded,
            RequiredIngredientProvider ingredientProvider,
            HighlightRenderer renderer
    ) {
        AdapterRegistry adapters = new AdapterRegistry();
        if (storageLoaded) {
            adapters.register(new SophisticatedStorageAdapter());
            EmiHighlightsPlus.LOGGER.info("Registered Sophisticated Storage highlight adapter");
        }
        if (backpacksLoaded) {
            adapters.register(new SophisticatedBackpackAdapter());
            EmiHighlightsPlus.LOGGER.info("Registered Sophisticated Backpacks highlight adapter");
        }

        ClientHighlightHandler handler = new ClientHighlightHandler(
                ingredientProvider,
                adapters,
                renderer
        );
        EmiInventorySourceFilter.register(menu -> ClientConfig.ENABLED.get()
                && menu instanceof StorageContainerMenuBase<?>
                && EmiApi.getHandledScreen() != null
                && adapters.find(EmiApi.getHandledScreen()).isPresent(), (menu, sources) -> {
            StorageContainerMenuBase<?> storageMenu = (StorageContainerMenuBase<?>) menu;
            return sources.stream()
                    .filter(slot -> !storageMenu.isStorageInventorySlot(slot.index))
                    .toList();
        });
        MinecraftForge.EVENT_BUS.addListener(handler::onContainerForeground);
    }
}
