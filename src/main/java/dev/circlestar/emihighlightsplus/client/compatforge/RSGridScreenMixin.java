package dev.circlestar.emihighlightsplus.client.compatforge;

import dev.circlestar.emihighlightsplus.client.RequiredIngredientProvider;
import dev.circlestar.emihighlightsplus.client.emi.EmiRequiredIngredientProvider;
import dev.circlestar.emihighlightsplus.client.rsforge.RSGridScreenAccess;
import dev.circlestar.emihighlightsplus.config.ClientConfig;
import dev.circlestar.emihighlightsplus.client.compat.OptionalCompatGuard;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import dev.circlestar.emihighlightsplus.client.rsforge.RSGridPriorityBridge;

@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.screen.grid.GridScreen", remap = false)
abstract class RSGridScreenMixin implements RSGridScreenAccess {
    @Unique private final EmiRequiredIngredientProvider eh$rsIngredients = new EmiRequiredIngredientProvider();
    @Unique private Object eh$rsLastInventory, eh$rsLastTree;
    @Unique private long eh$rsLastBatches = Long.MIN_VALUE;
    @Unique private boolean eh$rsLastEnabled, eh$rsLastCrafting, eh$rsPending, eh$rsPriorityApplied;
    @Unique private boolean eh$rsGridSnapshotReady;

    @Inject(method = "setView(Lcom/refinedmods/refinedstorage/screen/grid/view/IGridView;)V",
            at = @At("HEAD"), require = 1, remap = false)
    private void eh$rsWaitForGridSnapshot(@Coerce Object view, CallbackInfo ci) {
        eh$rsGridSnapshotReady = false;
    }

    @Inject(method = "drawGridTooltip(Lnet/minecraft/client/gui/GuiGraphics;Lcom/refinedmods/refinedstorage/screen/grid/stack/IGridStack;II)V",
            at = @At("HEAD"), cancellable = true, require = 1, remap = false)
    private void eh$rsWaitForTooltipSnapshot(GuiGraphics graphics, @Coerce Object stack,
                                              int mouseX, int mouseY, CallbackInfo ci) {
        if (RSGridPriorityBridge.available() && !eh$rsGridSnapshotReady) {
            ci.cancel();
        }
    }

    @Inject(method = "tick", at = @At("TAIL"), require = 1, remap = false)
    private void eh$rsRefresh(int mouseX, int mouseY, CallbackInfo ci) {
        if (!OptionalCompatGuard.RS.available()) return;
        try {
            eh$rsUpdatePriority();
        } catch (RuntimeException | LinkageError failure) {
            eh$rsPending = false;
            OptionalCompatGuard.RS.fail(failure);
        }
    }

    @Unique private void eh$rsUpdatePriority() {
        var inventory = dev.emi.emi.screen.EmiScreenManager.lastPlayerInventory;
        var tree = dev.emi.emi.bom.BoM.tree;
        long batches = tree == null ? 0 : tree.batches;
        boolean enabled = eh$rsPlayerOnlyProgress();
        boolean crafting = dev.emi.emi.bom.BoM.craftingMode;
        if (inventory != eh$rsLastInventory || tree != eh$rsLastTree || batches != eh$rsLastBatches
                || enabled != eh$rsLastEnabled || crafting != eh$rsLastCrafting) {
            eh$rsLastInventory = inventory;
            eh$rsLastTree = tree;
            eh$rsLastBatches = batches;
            eh$rsLastEnabled = enabled;
            eh$rsLastCrafting = crafting;
            // Do not sort the entire repository on every EMI inventory refresh when inactive.
            eh$rsPending = (enabled && crafting) || eh$rsPriorityApplied;
        }
        if (eh$rsPending) {
            if (RSGridPriorityBridge.refresh(this)) {
                eh$rsPriorityApplied = enabled && crafting;
                eh$rsPending = false;
            } else if (!RSGridPriorityBridge.available()) {
                eh$rsPending = false;
            }
        }
    }
    @Override public RequiredIngredientProvider.Snapshot eh$rsRequiredSnapshot() {
        return eh$rsIngredients.virtualSnapshot((AbstractContainerScreen<?>) (Object) this);
    }
    @Override public boolean eh$rsPlayerOnlyProgress() {
        if (!OptionalCompatGuard.RS.available()) return false;
        try {
            return ClientConfig.ENABLED.get() && ClientConfig.RS_ENABLED.get();
        } catch (RuntimeException | LinkageError failure) {
            OptionalCompatGuard.RS.fail(failure);
            return false;
        }
    }
    @Override public boolean eh$rsGridSnapshotReady() { return eh$rsGridSnapshotReady; }
    @Override public void eh$rsMarkGridSnapshotReady() { eh$rsGridSnapshotReady = true; }
}
