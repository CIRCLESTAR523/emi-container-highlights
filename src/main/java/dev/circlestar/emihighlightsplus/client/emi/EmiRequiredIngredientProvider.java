package dev.circlestar.emihighlightsplus.client.emi;

import dev.circlestar.emihighlightsplus.EmiHighlightsPlus;
import dev.circlestar.emihighlightsplus.client.RequiredIngredientProvider;
import dev.circlestar.emihighlightsplus.client.rsforge.RSGridScreenAccess;
import dev.circlestar.emihighlightsplus.client.projecteforge.ProjectECompatState;
import dev.emi.emi.api.recipe.handler.EmiRecipeHandler;
import dev.emi.emi.api.recipe.handler.StandardRecipeHandler;
import dev.emi.emi.api.recipe.EmiPlayerInventory;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.bom.BoM;
import dev.emi.emi.bom.ChanceMaterialCost;
import dev.emi.emi.bom.FlatMaterialCost;
import dev.emi.emi.bom.MaterialNode;
import dev.emi.emi.bom.MaterialTree;
import dev.emi.emi.bom.TreeCost;
import dev.emi.emi.registry.EmiRecipeFiller;
import dev.emi.emi.screen.EmiScreenManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public final class EmiRequiredIngredientProvider implements RequiredIngredientProvider {
    private static final Snapshot INACTIVE = new EmiSnapshot(Set.of(), Set.of(), false);
    private boolean handlerErrorLogged;
    private boolean progressErrorLogged;
    private MaterialTree cachedTree;
    private MaterialNode cachedGoal;
    private List<MaterialNode> cachedGoalChildren;
    private long cachedBatches = Long.MIN_VALUE;
    private Player cachedPlayer;
    private final List<ItemStack> cachedInventory = new ArrayList<>();
    private Set<EmiStack> cachedMissingIngredients = Set.of();
    private EmiPlayerInventory cachedEmiInventory;
    private Set<EmiStack> cachedVirtualRequired;
    private Snapshot cachedVirtualSnapshot;

    @Override
    public Snapshot snapshot(AbstractContainerScreen<?> screen) {
        return snapshot(screen, true);
    }

    /** Virtual grid entries are not vanilla slots; no handler slot suppression is needed. */
    public Snapshot virtualSnapshot(AbstractContainerScreen<?> screen) {
        return snapshot(screen, false);
    }

    @Override
    public Snapshot snapshotWithoutSlotInspection(AbstractContainerScreen<?> screen) {
        return virtualSnapshot(screen);
    }

    private Snapshot snapshot(AbstractContainerScreen<?> screen, boolean inspectSlots) {
        MaterialTree tree = BoM.tree;
        Player player = Minecraft.getInstance().player;
        if (!BoM.craftingMode || tree == null || tree.goal == null
                || tree.goal.children == null || player == null) {
            return INACTIVE;
        }

        ItemStack carried = screen.getMenu().getCarried();
        if ((screen instanceof RSGridScreenAccess rs && rs.eh$rsPlayerOnlyProgress())
                || ProjectECompatState.isSupported(screen)) {
            // Match virtual inventory progress: cursor-held stacks count after placement.
            carried = ItemStack.EMPTY;
        }
        Set<EmiStack> required = missingIngredients(
                tree,
                player,
                player.getInventory().items,
                carried
        );
        if (required.isEmpty()) {
            return INACTIVE;
        }

        if (!inspectSlots) {
            if (cachedVirtualRequired != required) {
                cachedVirtualRequired = required;
                cachedVirtualSnapshot = new EmiSnapshot(required, Set.of(), true);
            }
            return cachedVirtualSnapshot;
        }
        return new EmiSnapshot(required, collectSuppressedSlots(screen), true);
    }

    private Set<EmiStack> missingIngredients(
            MaterialTree tree,
            Player player,
            List<ItemStack> inventory,
            ItemStack carried
    ) {
        boolean treeUnchanged = cachedTree == tree
                && cachedGoal == tree.goal
                && cachedGoalChildren == tree.goal.children
                && cachedBatches == tree.batches
                && cachedPlayer == player;
        EmiPlayerInventory emiInventory = EmiScreenManager.lastPlayerInventory;
        if (treeUnchanged) {
            if (emiInventory != null && cachedEmiInventory == emiInventory) {
                return cachedMissingIngredients;
            }
            if (inventoryMatches(inventory, carried)) {
                cachedEmiInventory = emiInventory;
                return cachedMissingIngredients;
            }
        }

        cachedEmiInventory = emiInventory;
        cachedTree = tree;
        cachedGoal = tree.goal;
        cachedGoalChildren = tree.goal.children;
        cachedBatches = tree.batches;
        cachedPlayer = player;
        cachedInventory.clear();
        List<EmiStack> playerStacks = new ArrayList<>(inventory.size() + 1);
        for (ItemStack stack : inventory) {
            cachedInventory.add(stack.copy());
            if (!stack.isEmpty()) {
                playerStacks.add(EmiStack.of(stack));
            }
        }
        ItemStack cursor = carried == null ? ItemStack.EMPTY : carried;
        cachedInventory.add(cursor.copy());
        if (!cursor.isEmpty()) {
            playerStacks.add(EmiStack.of(cursor));
        }

        try {
            MaterialNode goal = copyNode(tree.goal, new IdentityHashMap<>());
            TreeCost cost = new TreeCost();
            cost.calculateProgress(goal, tree.batches, new EmiPlayerInventory(playerStacks));
            Set<EmiStack> missing = new HashSet<>();
            for (FlatMaterialCost material : cost.costs.values()) {
                if (material.amount > 0 && material.ingredient != null) {
                    missing.addAll(material.ingredient.getEmiStacks());
                }
            }
            for (ChanceMaterialCost material : cost.chanceCosts.values()) {
                if (material.getEffectiveAmount() > 0 && material.ingredient != null) {
                    missing.addAll(material.ingredient.getEmiStacks());
                }
            }
            cachedMissingIngredients = Set.copyOf(missing);
        } catch (RuntimeException exception) {
            cachedMissingIngredients = Set.of();
            if (!progressErrorLogged) {
                progressErrorLogged = true;
                EmiHighlightsPlus.LOGGER.warn("Failed to calculate missing EMI materials for player inventory", exception);
            }
        }
        return cachedMissingIngredients;
    }

    private boolean inventoryMatches(List<ItemStack> inventory, ItemStack carried) {
        if (cachedInventory.size() != inventory.size() + 1) {
            return false;
        }
        for (int i = 0; i < inventory.size(); i++) {
            if (!ItemStack.matches(cachedInventory.get(i), inventory.get(i))) {
                return false;
            }
        }
        return ItemStack.matches(
                cachedInventory.get(inventory.size()),
                carried == null ? ItemStack.EMPTY : carried
        );
    }

    private static MaterialNode copyNode(MaterialNode node, IdentityHashMap<MaterialNode, MaterialNode> copies) {
        MaterialNode existing = copies.get(node);
        if (existing != null) {
            return existing;
        }
        MaterialNode copy = new MaterialNode(node);
        copies.put(node, copy);
        copy.consumeChance = node.consumeChance;
        copy.produceChance = node.produceChance;
        copy.catalyst = node.catalyst;
        copy.state = node.state;
        if (node.children != null) {
            copy.children = new ArrayList<>(node.children.size());
            for (MaterialNode child : node.children) {
                copy.children.add(copyNode(child, copies));
            }
        }
        return copy;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private Set<Slot> collectSuppressedSlots(AbstractContainerScreen<?> screen) {
        Set<Slot> suppressed = new HashSet<>();
        try {
            List<EmiRecipeHandler<?>> handlers = (List) EmiRecipeFiller.getAllHandlers((AbstractContainerScreen) screen);
            for (EmiRecipeHandler<?> handler : handlers) {
                if (handler instanceof StandardRecipeHandler standardHandler) {
                    suppressed.addAll(standardHandler.getInputSources(screen.getMenu()));
                    suppressed.addAll(standardHandler.getCraftingSlots(screen.getMenu()));
                }
            }
        } catch (Throwable throwable) {
            if (!handlerErrorLogged) {
                handlerErrorLogged = true;
                EmiHighlightsPlus.LOGGER.warn(
                        "Failed to inspect EMI recipe handler input slots; compatibility highlights are skipped to avoid double rendering",
                        throwable
                );
            }
            suppressed.clear();
        }
        return Set.copyOf(suppressed);
    }

    private record EmiSnapshot(Set<EmiStack> required, Set<Slot> suppressed, boolean active) implements Snapshot {
        @Override
        public boolean isActive() {
            return active;
        }

        @Override
        public boolean isRequired(ItemStack stack) {
            return !stack.isEmpty() && required.contains(EmiStack.of(stack));
        }

        @Override
        public boolean wasSuppressedByEmi(Slot slot) {
            return suppressed.contains(slot);
        }

        @Override
        public int requiredStackCount() {
            return required.size();
        }

        @Override
        public int suppressedSlotCount() {
            return suppressed.size();
        }

        @Override
        public String debugRequiredStacks(int limit) {
            return required.stream()
                    .limit(limit)
                    .map(stack -> stack.getId() + " nbt=" + stack.getNbt())
                    .collect(Collectors.joining(", ", "[", required.size() > limit ? ", ...]" : "]"));
        }
    }
}
