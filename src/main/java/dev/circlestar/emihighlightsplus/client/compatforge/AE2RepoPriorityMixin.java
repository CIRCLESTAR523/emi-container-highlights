package dev.circlestar.emihighlightsplus.client.compatforge;
import dev.circlestar.emihighlightsplus.client.ae2forge.AE2PriorityScreen;
import dev.circlestar.emihighlightsplus.client.ae2forge.AE2PriorityBridge;
import dev.circlestar.emihighlightsplus.client.compat.OptionalCompatGuard;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.ArrayList;

@Pseudo
@Mixin(targets = "appeng.client.gui.me.common.Repo", remap = false)
abstract class AE2RepoPriorityMixin {
    @Shadow @Final private ArrayList<Object> view;
    @Inject(method = "getComparator", at = @At("RETURN"), cancellable = true, require = 1, remap = false)
    private void eh$priority(CallbackInfoReturnable<Comparator<Object>> cir) {
        if (!OptionalCompatGuard.AE2.available()) return;
        try {
            eh$preparePriority(cir);
        } catch (RuntimeException | LinkageError failure) {
            OptionalCompatGuard.AE2.fail(failure);
        }
    }

    @Unique private void eh$preparePriority(CallbackInfoReturnable<Comparator<Object>> cir) {
        var screen = Minecraft.getInstance().screen;
        if (!(screen instanceof AE2PriorityScreen access) || !access.eh$playerOnlyProgress()
                || !AE2PriorityBridge.owns(screen, this)) return;
        var snapshot = access.eh$requiredSnapshot();
        if (!snapshot.isActive()) return;
        var original = cir.getReturnValue();
        var required = new IdentityHashMap<Object, Boolean>();
        // Resolve before sorting so an API failure cannot change comparator behavior mid-sort.
        for (Object entry : view) {
            required.put(entry, snapshot.isRequired(AE2PriorityBridge.stack(entry)));
        }
        if (!AE2PriorityBridge.available()) return;
        cir.setReturnValue((left, right) -> {
            boolean a = required.getOrDefault(left, false);
            boolean b = required.getOrDefault(right, false);
            return a == b ? original.compare(left, right) : a ? -1 : 1;
        });
    }
}
