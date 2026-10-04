package dev.circlestar.emihighlightsplus.client.compatforge;

import dev.circlestar.emihighlightsplus.client.HighlightRenderer;
import dev.circlestar.emihighlightsplus.client.rsforge.RSGridPriorityBridge;
import dev.circlestar.emihighlightsplus.client.rsforge.RSGridScreenAccess;
import dev.circlestar.emihighlightsplus.client.compat.OptionalCompatGuard;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.screen.BaseScreen", remap = false)
abstract class RSGridHighlightMixin {
    @Unique private final HighlightRenderer eh$rsRenderer = new HighlightRenderer();
    @Shadow public abstract void renderQuantity(GuiGraphics graphics, int x, int y, String amount, int color);

    @Inject(method = "renderItem(Lnet/minecraft/client/gui/GuiGraphics;IILnet/minecraft/world/item/ItemStack;ZLjava/lang/String;I)V",
            at = @At("HEAD"), cancellable = true, require = 1, remap = false)
    private void eh$rsWaitForInitialGridSnapshot(GuiGraphics graphics, int x, int y, ItemStack stack,
                                                 boolean gridDecorations, String amount, int color, CallbackInfo ci) {
        if (gridDecorations && RSGridPriorityBridge.available()
                && this instanceof RSGridScreenAccess access && !access.eh$rsGridSnapshotReady()) {
            ci.cancel();
        }
    }

    @Inject(method = "renderItem(Lnet/minecraft/client/gui/GuiGraphics;IILnet/minecraft/world/item/ItemStack;ZLjava/lang/String;I)V",
            at = @At("RETURN"), require = 1, remap = false)
    private void eh$rsHighlight(GuiGraphics graphics, int x, int y, ItemStack stack,
                                boolean gridDecorations, String amount, int color, CallbackInfo ci) {
        if (!OptionalCompatGuard.RS.available()) return;
        try {
            eh$rsDrawHighlight(graphics, x, y, stack, gridDecorations, amount, color);
        } catch (RuntimeException | LinkageError failure) {
            OptionalCompatGuard.RS.fail(failure);
        }
    }

    @Unique private void eh$rsDrawHighlight(GuiGraphics graphics, int x, int y, ItemStack stack,
                                          boolean gridDecorations, String amount, int color) {
        if (!(this instanceof RSGridScreenAccess access) || !gridDecorations
                || !access.eh$rsPlayerOnlyProgress()) return;
        var snapshot = access.eh$rsRequiredSnapshot();
        if (!snapshot.isActive() || !snapshot.isRequired(stack)) return;
        eh$rsRenderer.render(graphics, x, y);
        eh$rsRenderer.renderDecorationLayer(graphics, () -> {
            graphics.renderItemDecorations(Minecraft.getInstance().font, stack, x, y, "");
        });
        if (amount != null) {
            eh$rsRenderer.renderDecorationLayer(graphics, 300.0F,
                    () -> renderQuantity(graphics, x, y, amount, color));
        }
    }
}
