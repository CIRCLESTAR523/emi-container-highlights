package dev.circlestar.emihighlightsplus.client.projecteforge;

import dev.circlestar.emihighlightsplus.config.ClientConfig;
import dev.circlestar.emihighlightsplus.client.compat.OptionalCompatGuard;
import dev.emi.emi.bom.BoM;
import dev.emi.emi.runtime.EmiFavorites;
import moze_intel.projecte.api.ItemInfo;
import moze_intel.projecte.gameObjs.container.TransmutationContainer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.common.MinecraftForge;

import java.util.HashSet;
import java.util.Set;

/** Updates the ProjectE output ordering only when the active EMI demand changes. */
public final class ProjectEForgePriorityController {
    private ProjectEForgePriorityController() {
    }

    public static void initialize() {
        MinecraftForge.EVENT_BUS.addListener(ProjectEForgePriorityController::onClientTick);
    }

    private static void onClientTick(TickEvent.ClientTickEvent event) {
        if (!OptionalCompatGuard.PROJECT_E.available()) return;
        try {
            updatePriority(event);
        } catch (RuntimeException | LinkageError failure) {
            OptionalCompatGuard.PROJECT_E.fail(failure);
        }
    }

    private static void updatePriority(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END
                || !(Minecraft.getInstance().screen instanceof AbstractContainerScreen<?> screen)
                || !ProjectECompatState.isSupported(screen)
                || !(screen.getMenu() instanceof TransmutationContainer menu)
                || !(menu.transmutationInventory instanceof ProjectEForgePriorityAccess access)) {
            return;
        }

        Set<ItemInfo> required = new HashSet<>();
        if (BoM.craftingMode && BoM.tree != null) {
            for (var favorite : EmiFavorites.syntheticFavorites) {
                for (var stack : favorite.getEmiStacks()) {
                    var item = stack.getItemStack();
                    if (!item.isEmpty()) {
                        required.add(ItemInfo.fromStack(item));
                    }
                }
            }
        }
        access.eh$updatePriority(Set.copyOf(required));
    }
}
