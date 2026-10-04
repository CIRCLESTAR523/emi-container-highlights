package dev.circlestar.emihighlightsplus.client.projecteforge;

import dev.circlestar.emihighlightsplus.client.adapter.ContainerHighlightAdapter;
import dev.circlestar.emihighlightsplus.client.adapter.HighlightTarget;
import moze_intel.projecte.gameObjs.container.TransmutationContainer;
import moze_intel.projecte.gameObjs.container.slots.transmutation.SlotOutput;
import moze_intel.projecte.gameObjs.gui.GUITransmutation;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

import java.util.stream.Stream;

/** Table and Tablet share the PE1.0.1 transmutation screen and output slots. */
public final class ProjectETransmutationAdapter implements ContainerHighlightAdapter {
    @Override
    public boolean supports(AbstractContainerScreen<?> screen) {
        return ProjectECompatState.isSupported(screen);
    }

    @Override
    public Stream<HighlightTarget> getVisibleTargets(AbstractContainerScreen<?> screen) {
        if (!supports(screen)) {
            return Stream.empty();
        }
        return screen.getMenu().slots.stream()
                .filter(slot -> slot instanceof SlotOutput && slot.isActive() && !slot.getItem().isEmpty())
                .map(slot -> new HighlightTarget(slot, slot.getItem(), slot.x, slot.y));
    }

    @Override
    public boolean requiresEmiSuppression() {
        // ProjectE's learned-output slots are not an EMI recipe input source.
        return false;
    }

    @Override
    public String id() {
        return "projecte_transmutation";
    }

    public static boolean isTransmutationScreen(AbstractContainerScreen<?> screen) {
        return screen instanceof GUITransmutation && screen.getMenu() instanceof TransmutationContainer;
    }
}
