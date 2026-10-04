package dev.circlestar.emihighlightsplus.client.compatforge;

import dev.circlestar.emihighlightsplus.client.rsforge.RSGridPriorityBridge;
import dev.circlestar.emihighlightsplus.client.rsforge.RSGridScreenAccess;
import dev.circlestar.emihighlightsplus.EmiHighlightsPlus;
import dev.circlestar.emihighlightsplus.config.ClientConfig;
import dev.circlestar.emihighlightsplus.client.compat.OptionalCompatGuard;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.*;

@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.screen.grid.view.GridViewImpl", remap = false)
abstract class RSGridViewPriorityMixin {
    @Shadow @Final protected Map<UUID, Object> map;
    @Unique private final dev.circlestar.emihighlightsplus.client.rsforge.RSRequiredEntryCache eh$requiredCache =
            new dev.circlestar.emihighlightsplus.client.rsforge.RSRequiredEntryCache();
    @Unique private boolean eh$receivedFullSnapshot;
    @Unique private int eh$preSnapshotDeltas;

    // Observe synchronization only. Never suppress, replay, or change an RS update.
    @Inject(method = "setStacks", at = @At("RETURN"), require = 1, remap = false)
    private void eh$observeFullSnapshot(List<?> stacks, CallbackInfo ci) {
        if (!OptionalCompatGuard.RS.available()) return;
        try {
            eh$markFullSnapshot(stacks);
        } catch (RuntimeException | LinkageError failure) {
            OptionalCompatGuard.RS.fail(failure);
        }
    }

    @Unique private void eh$markFullSnapshot(List<?> stacks) {
        eh$receivedFullSnapshot = true;
        Object screen = Minecraft.getInstance().screen;
        if (screen instanceof RSGridScreenAccess access && RSGridPriorityBridge.owns(screen, this)) {
            access.eh$rsMarkGridSnapshotReady();
        }
        if (ClientConfig.DEBUG.get() && ClientConfig.ENABLED.get() && ClientConfig.RS_ENABLED.get()) {
            EmiHighlightsPlus.LOGGER.info("RS sync debug: view={} full snapshot entries={}, preceding deltas={}",
                    System.identityHashCode(this), stacks.size(), eh$preSnapshotDeltas);
        }
    }

    @Inject(method = "postChange", at = @At("HEAD"), require = 1, remap = false)
    private void eh$observeEarlyDelta(@Coerce Object entry, int change, CallbackInfo ci) {
        if (!OptionalCompatGuard.RS.available()) return;
        try {
            eh$logEarlyDelta(entry, change);
        } catch (RuntimeException | LinkageError failure) {
            OptionalCompatGuard.RS.fail(failure);
        }
    }

    @Unique private void eh$logEarlyDelta(Object entry, int change) {
        if (!eh$receivedFullSnapshot && ClientConfig.DEBUG.get()
                && ClientConfig.ENABLED.get() && ClientConfig.RS_ENABLED.get()) {
            if (++eh$preSnapshotDeltas <= 3) {
                EmiHighlightsPlus.LOGGER.info("RS sync debug: view={} delta before full snapshot, change={}, entry={}",
                        System.identityHashCode(this), change, System.identityHashCode(entry));
            }
        }
    }

    @Inject(method = "getActiveSort", at = @At("RETURN"), cancellable = true, require = 1, remap = false)
    private void eh$requiredFirst(CallbackInfoReturnable<Comparator<Object>> ci) {
        if (!OptionalCompatGuard.RS.available()) return;
        try {
            eh$prepareRequiredFirst(ci);
        } catch (RuntimeException | LinkageError failure) {
            OptionalCompatGuard.RS.fail(failure);
        }
    }

    @Unique private void eh$prepareRequiredFirst(CallbackInfoReturnable<Comparator<Object>> ci) {
        Object screen = Minecraft.getInstance().screen;
        if (!(screen instanceof RSGridScreenAccess access) || !access.eh$rsPlayerOnlyProgress()
                || !RSGridPriorityBridge.owns(screen, this)) return;
        var snapshot = access.eh$rsRequiredSnapshot();
        if (!snapshot.isActive()) return;
        Comparator<Object> original = ci.getReturnValue();
        Predicate<Object> classify = entry -> snapshot.isRequired(RSGridPriorityBridge.stack(entry));
        // Cache every result, including failure fallback, for this sort's entire lifetime.
        // Switching to the original comparator mid-sort would violate its contract.
        ci.setReturnValue(eh$requiredCache.comparator(snapshot, original,
                entry -> OptionalCompatGuard.RS.classify(classify, entry), map.values()));
    }
}
