package dev.circlestar.emihighlightsplus.client;

import dev.circlestar.emihighlightsplus.EmiHighlightsPlus;
import dev.circlestar.emihighlightsplus.client.adapter.AdapterRegistry;
import dev.circlestar.emihighlightsplus.client.adapter.ContainerHighlightAdapter;
import dev.circlestar.emihighlightsplus.client.adapter.HighlightTarget;
import dev.circlestar.emihighlightsplus.config.ClientConfig;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraftforge.client.event.ContainerScreenEvent;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public final class ClientHighlightHandler {
    private static final long DEBUG_INTERVAL_NANOS = TimeUnit.SECONDS.toNanos(5);

    private final RequiredIngredientProvider ingredientProvider;
    private final AdapterRegistry adapters;
    private final HighlightRenderer renderer;
    private long lastDebugLog;

    public ClientHighlightHandler(
            RequiredIngredientProvider ingredientProvider,
            AdapterRegistry adapters,
            HighlightRenderer renderer
    ) {
        this.ingredientProvider = ingredientProvider;
        this.adapters = adapters;
        this.renderer = renderer;
    }

    public void onContainerForeground(ContainerScreenEvent.Render.Foreground event) {
        if (!ClientConfig.ENABLED.get()) {
            return;
        }

        AbstractContainerScreen<?> screen = event.getContainerScreen();
        ContainerHighlightAdapter adapter = adapters.find(screen).orElse(null);
        if (adapter == null) {
            return;
        }

        RequiredIngredientProvider.Snapshot snapshot = adapter.requiresEmiSuppression()
                ? ingredientProvider.snapshot(screen)
                : ingredientProvider.snapshotWithoutSlotInspection(screen);
        if (!snapshot.isActive()) {
            logDebug(screen, adapter, snapshot, List.of(), 0);
            return;
        }

        List<HighlightTarget> visibleTargets = adapter.getVisibleTargets(screen).toList();
        int highlighted = 0;
        for (HighlightTarget target : visibleTargets) {
            if ((!adapter.requiresEmiSuppression() || snapshot.wasSuppressedByEmi(target.slot()))
                    && snapshot.isRequired(target.stack())) {
                renderer.render(event.getGuiGraphics(), target);
                renderer.renderDecorations(event.getGuiGraphics(), target);
                highlighted++;
            }
        }

        logDebug(screen, adapter, snapshot, visibleTargets, highlighted);
    }

    private void logDebug(
            AbstractContainerScreen<?> screen,
            ContainerHighlightAdapter adapter,
            RequiredIngredientProvider.Snapshot snapshot,
            List<HighlightTarget> visibleTargets,
            int highlighted
    ) {
        if (!ClientConfig.DEBUG.get()) {
            return;
        }
        long now = System.nanoTime();
        if (now - lastDebugLog < DEBUG_INTERVAL_NANOS) {
            return;
        }
        lastDebugLog = now;
        EmiHighlightsPlus.LOGGER.info(
                "Highlight debug: screen={}, adapter={}, active={}, visibleStorageSlots={}, requiredStacks={}, emiSuppressedSlots={}, highlighted={}, visibleSample={}, requiredSample={}",
                screen.getClass().getName(),
                adapter.id(),
                snapshot.isActive(),
                visibleTargets.size(),
                snapshot.requiredStackCount(),
                snapshot.suppressedSlotCount(),
                highlighted,
                visibleTargets.stream()
                        .limit(8)
                        .map(target -> BuiltInRegistries.ITEM.getKey(target.stack().getItem())
                                + "x" + target.stack().getCount()
                                + " nbt=" + target.stack().getTag()
                                + " required=" + snapshot.isRequired(target.stack()))
                        .collect(Collectors.joining(", ", "[", visibleTargets.size() > 8 ? ", ...]" : "]")),
                snapshot.debugRequiredStacks(8)
        );
    }
}
