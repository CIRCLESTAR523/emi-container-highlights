package dev.circlestar.emihighlightsplus.client.compatforge;
import dev.circlestar.emihighlightsplus.client.ae2forge.AE2PriorityScreen;
import dev.circlestar.emihighlightsplus.client.ae2forge.AE2PriorityBridge;
import dev.circlestar.emihighlightsplus.client.compat.OptionalCompatGuard;

import dev.circlestar.emihighlightsplus.client.HighlightRenderer;
import dev.circlestar.emihighlightsplus.client.emi.EmiRequiredIngredientProvider;
import dev.circlestar.emihighlightsplus.config.ClientConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fixed AE2 15.4.9 render contract; no AE2 classes are linked by this class. */
@Pseudo
@Mixin(targets = "appeng.client.gui.me.common.MEStorageScreen", remap = false)
abstract class AE2HighlightMixin implements AE2PriorityScreen {
    @Unique private final EmiRequiredIngredientProvider eh$ingredients = new EmiRequiredIngredientProvider();
    @Unique private final HighlightRenderer eh$renderer = new HighlightRenderer();
    @Unique private boolean eh$quantityLayer;
    @Unique private Object eh$lastInventory;
    @Unique private Object eh$lastTree;
    @Unique private long eh$lastBatches = Long.MIN_VALUE;
    @Unique private boolean eh$lastEnabled;
    @Unique private boolean eh$lastCrafting;

    @Override public boolean eh$playerOnlyProgress() {
        if (!OptionalCompatGuard.AE2.available()) return false;
        try {
            return ClientConfig.ENABLED.get() && ClientConfig.AE2_ENABLED.get();
        } catch (RuntimeException | LinkageError failure) {
            OptionalCompatGuard.AE2.fail(failure);
            return false;
        }
    }
    @Override public dev.circlestar.emihighlightsplus.client.RequiredIngredientProvider.Snapshot eh$requiredSnapshot() {
        return eh$ingredients.snapshot((AbstractContainerScreen<?>) (Object) this);
    }

    @Inject(method = "updateBeforeRender", at = @At("TAIL"), require = 1, remap = false)
    private void eh$refreshPriority(CallbackInfo ci) {
        if (!OptionalCompatGuard.AE2.available()) return;
        try {
            eh$updatePriority();
        } catch (RuntimeException | LinkageError failure) {
            OptionalCompatGuard.AE2.fail(failure);
        }
    }

    @Unique private void eh$updatePriority() {
        var inventory = dev.emi.emi.screen.EmiScreenManager.lastPlayerInventory;
        var tree = dev.emi.emi.bom.BoM.tree;
        long batches = tree == null ? 0 : tree.batches;
        boolean enabled = eh$playerOnlyProgress();
        boolean crafting = dev.emi.emi.bom.BoM.craftingMode;
        if (inventory != eh$lastInventory || tree != eh$lastTree || batches != eh$lastBatches
                || enabled != eh$lastEnabled || crafting != eh$lastCrafting) {
            eh$lastInventory = inventory;
            eh$lastTree = tree;
            eh$lastBatches = batches;
            eh$lastEnabled = enabled;
            eh$lastCrafting = crafting;
            AE2PriorityBridge.refresh(this);
        }
    }

    @Inject(method = {"renderSlot", "m_280092_"}, at = @At(
            value = "INVOKE",
            target = "Lappeng/api/client/AEKeyRendering;drawInGui(Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/gui/GuiGraphics;IILappeng/api/stacks/AEKey;)V",
            shift = At.Shift.AFTER), require = 1, remap = false)
    private void eh$highlight(GuiGraphics graphics, Slot slot, CallbackInfo ci) {
        if (!eh$playerOnlyProgress()) return;
        try {
            eh$drawHighlight(graphics, slot);
        } catch (RuntimeException | LinkageError failure) {
            eh$releaseQuantityLayer(graphics);
            OptionalCompatGuard.AE2.fail(failure);
        }
    }

    @Unique private void eh$drawHighlight(GuiGraphics graphics, Slot slot) {
        var screen = (AbstractContainerScreen<?>) (Object) this;
        var snapshot = eh$ingredients.snapshot(screen);
        if (!snapshot.isActive() || !snapshot.isRequired(slot.getItem())) {
            return;
        }
        eh$renderer.render(graphics, slot.x, slot.y);
        // AE2 renders its amount / craft marker after drawInGui, not vanilla decoration.
        graphics.pose().pushPose();
        eh$quantityLayer = true;
        graphics.pose().translate(0, 0, HighlightRenderer.decorationOffset(200.0F));
    }

    @Inject(method = {"renderSlot", "m_280092_"}, at = @At("RETURN"), require = 1, remap = false)
    private void eh$restoreQuantityLayer(GuiGraphics graphics, Slot slot, CallbackInfo ci) {
        eh$releaseQuantityLayer(graphics);
    }

    @Unique private void eh$releaseQuantityLayer(GuiGraphics graphics) {
        if (eh$quantityLayer) {
            eh$quantityLayer = false;
            try {
                graphics.pose().popPose();
            } catch (RuntimeException | LinkageError failure) {
                OptionalCompatGuard.AE2.fail(failure);
            }
        }
    }
}
