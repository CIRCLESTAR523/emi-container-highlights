package dev.circlestar.emihighlightsplus.client.emi.mixin;

import dev.circlestar.emihighlightsplus.client.emi.EmiInventorySourceFilter;
import dev.circlestar.emihighlightsplus.EmiHighlightsPlus;
import dev.circlestar.emihighlightsplus.client.projecteforge.ProjectECompatState;
import dev.circlestar.emihighlightsplus.client.compat.OptionalCompatGuard;
import dev.emi.emi.api.recipe.EmiPlayerInventory;
import dev.emi.emi.api.recipe.handler.StandardRecipeHandler;
import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.registry.EmiRecipeFiller;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(value = EmiPlayerInventory.class, remap = false)
public abstract class EmiPlayerInventoryMixin {
    @Unique private static boolean emiHighlightsPlus$loggedProgressFilter;

    // Bypass the grid handler before it builds a network inventory. RETURN is too late.
    @Inject(method = "of(Lnet/minecraft/world/entity/player/Player;)Ldev/emi/emi/api/recipe/EmiPlayerInventory;",
            at = @At("HEAD"), cancellable = true, require = 1)
    private static void emiHighlightsPlus$rsProgressBeforeHandler(Player player, CallbackInfoReturnable<EmiPlayerInventory> cir) {
        if (player == null) return;
        var screen = EmiApi.getHandledScreen();
        boolean rsProgress = screen instanceof dev.circlestar.emihighlightsplus.client.rsforge.RSGridScreenAccess rs
                && rs.eh$rsPlayerOnlyProgress();
        if (!rsProgress && !ProjectECompatState.isSupported(screen)) return;
        OptionalCompatGuard guard = rsProgress ? OptionalCompatGuard.RS : OptionalCompatGuard.PROJECT_E;
        try {
            emiHighlightsPlus$virtualPlayerInventory(player, cir);
        } catch (RuntimeException | LinkageError failure) {
            guard.fail(failure);
        }
    }

    @Unique private static void emiHighlightsPlus$virtualPlayerInventory(Player player,
            CallbackInfoReturnable<EmiPlayerInventory> cir) {
        List<EmiStack> stacks = new ArrayList<>();
        for (var stack : player.getInventory().items) {
            if (!stack.isEmpty()) stacks.add(EmiStack.of(stack));
        }
        // A stack picked up from virtual storage is not counted until placed in inventory.
        cir.setReturnValue(new EmiPlayerInventory(stacks));
    }

    @Inject(
            method = "of(Lnet/minecraft/world/entity/player/Player;)Ldev/emi/emi/api/recipe/EmiPlayerInventory;",
            at = @At("RETURN"),
            cancellable = true,
            require = 1
    )
    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void emiHighlightsPlus$progressSources(Player player, CallbackInfoReturnable<EmiPlayerInventory> cir) {
        var screen = EmiApi.getHandledScreen();
        if (player == null || screen == null) return;
        boolean playerOnlyProgress = screen instanceof dev.circlestar.emihighlightsplus.client.ae2forge.AE2PriorityScreen ae2
                && ae2.eh$playerOnlyProgress();
        if (playerOnlyProgress) {
            try {
                List<EmiStack> inventory = new ArrayList<>();
                for (var stack : player.getInventory().items) {
                    if (!stack.isEmpty()) inventory.add(EmiStack.of(stack));
                }
                var cursor = screen.getMenu().getCarried();
                if (!cursor.isEmpty()) inventory.add(EmiStack.of(cursor));
                cir.setReturnValue(new EmiPlayerInventory(inventory));
            } catch (RuntimeException | LinkageError failure) {
                OptionalCompatGuard.AE2.fail(failure);
            }
            return;
        }
        if (!EmiInventorySourceFilter.appliesTo(screen.getMenu())) {
            return;
        }
        List handlers = EmiRecipeFiller.getAllHandlers(screen);
        if (handlers.isEmpty() || !(handlers.get(0) instanceof StandardRecipeHandler handler)) {
            return;
        }
        List<Slot> sources = handler.getInputSources(screen.getMenu());
        List<Slot> filtered = EmiInventorySourceFilter.filter(screen.getMenu(), sources);
        if (filtered == sources) {
            return;
        }
        List<EmiStack> stacks = new ArrayList<>();
        var carried = screen.getMenu().getCarried();
        if (!carried.isEmpty()) {
            stacks.add(EmiStack.of(carried));
        }
        for (Slot slot : filtered) {
            if (slot.mayPickup(player) && !slot.getItem().isEmpty()) {
                stacks.add(EmiStack.of(slot.getItem()));
            }
        }
        cir.setReturnValue(new EmiPlayerInventory(stacks));
        if (!emiHighlightsPlus$loggedProgressFilter && sources.size() > filtered.size()) {
            emiHighlightsPlus$loggedProgressFilter = true;
            EmiHighlightsPlus.LOGGER.info(
                    "EMI progress inventory: excluded {} storage source slots; kept {} non-storage source slots",
                    sources.size() - filtered.size(), filtered.size()
            );
        }
    }
}
