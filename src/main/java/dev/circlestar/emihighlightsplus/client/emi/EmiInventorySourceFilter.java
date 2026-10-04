package dev.circlestar.emihighlightsplus.client.emi;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Predicate;

/** Filters progress inventory independently of recipe-transfer input sources. */
public final class EmiInventorySourceFilter {
    private static BiFunction<AbstractContainerMenu, List<Slot>, List<Slot>> filter = (menu, slots) -> slots;
    private static Predicate<AbstractContainerMenu> applies = menu -> false;

    private EmiInventorySourceFilter() {
    }

    public static void register(Predicate<AbstractContainerMenu> supportedMenu,
                                BiFunction<AbstractContainerMenu, List<Slot>, List<Slot>> sourceFilter) {
        applies = supportedMenu;
        filter = sourceFilter;
    }

    public static boolean appliesTo(AbstractContainerMenu menu) {
        return applies.test(menu);
    }

    public static List<Slot> filter(AbstractContainerMenu menu, List<Slot> sources) {
        return filter.apply(menu, sources);
    }
}
