package dev.circlestar.emihighlightsplus.client.compatforge;

import dev.circlestar.emihighlightsplus.client.projecteforge.ProjectEForgePriorityAccess;
import dev.circlestar.emihighlightsplus.client.projecteforge.ProjectEForgePrioritySession;
import dev.circlestar.emihighlightsplus.config.ClientConfig;
import dev.circlestar.emihighlightsplus.client.compat.OptionalCompatGuard;
import moze_intel.projecte.api.ItemInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Comparator;
import java.util.Set;
import java.util.IdentityHashMap;
import java.util.function.Predicate;
import java.util.stream.Stream;

@Pseudo
@Mixin(targets = "moze_intel.projecte.gameObjs.container.inventory.TransmutationInventory", remap = false)
abstract class ProjectETransmutationPriorityMixin implements ProjectEForgePriorityAccess {
    @Shadow public int searchpage;
    @Shadow public abstract void updateClientTargets();

    @Unique private Set<ItemInfo> eh$required = Set.of();

    @Override
    public void eh$updatePriority(Set<ItemInfo> required) {
        if (!OptionalCompatGuard.PROJECT_E.available()) return;
        try {
            eh$applyPriority(required);
        } catch (RuntimeException | LinkageError failure) {
            eh$required = Set.of();
            OptionalCompatGuard.PROJECT_E.fail(failure);
        }
    }

    @Unique private void eh$applyPriority(Set<ItemInfo> required) {
        if (!ProjectEForgePrioritySession.matches(this)) {
            return;
        }
        Set<ItemInfo> next = Set.copyOf(required);
        if (eh$required.equals(next)) {
            return;
        }
        eh$required = next;
        // Required entries may be on a later ProjectE page; expose the promoted group immediately.
        searchpage = 0;
        updateClientTargets();
    }

    @Redirect(method = "updateClientTargets()V", at = @At(value = "INVOKE",
            target = "Ljava/util/stream/Stream;sorted(Ljava/util/Comparator;)Ljava/util/stream/Stream;"),
            require = 1, remap = false)
    private Stream<ItemInfo> eh$requiredFirst(Stream<ItemInfo> candidates, Comparator<ItemInfo> original) {
        if (!OptionalCompatGuard.PROJECT_E.available()) return candidates.sorted(original);
        try {
            return eh$sortRequiredFirst(candidates, original);
        } catch (RuntimeException | LinkageError failure) {
            OptionalCompatGuard.PROJECT_E.fail(failure);
            return candidates.sorted(original);
        }
    }

    @Unique private Stream<ItemInfo> eh$sortRequiredFirst(Stream<ItemInfo> candidates, Comparator<ItemInfo> original) {
        if (!ProjectEForgePrioritySession.matches(this) || eh$required.isEmpty()
                || !ClientConfig.ENABLED.get() || !ClientConfig.PROJECT_E_ENABLED.get()) {
            return candidates.sorted(original);
        }
        Set<ItemInfo> required = eh$required;
        Predicate<ItemInfo> classify = required::contains;
        var classified = new IdentityHashMap<ItemInfo, Boolean>();
        // Classification may run lazily, but once assigned its result must not change mid-sort.
        Predicate<ItemInfo> safeClassify = item -> OptionalCompatGuard.PROJECT_E.classify(classify, item);
        return candidates.sorted((left, right) -> {
            boolean leftRequired = classified.computeIfAbsent(left, safeClassify::test);
            boolean rightRequired = classified.computeIfAbsent(right, safeClassify::test);
            if (leftRequired != rightRequired) {
                return leftRequired ? -1 : 1;
            }
            return original.compare(left, right);
        });
    }
}
