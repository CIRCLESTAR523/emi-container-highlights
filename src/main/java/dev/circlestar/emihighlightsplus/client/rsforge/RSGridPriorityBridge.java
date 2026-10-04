package dev.circlestar.emihighlightsplus.client.rsforge;

import dev.circlestar.emihighlightsplus.client.compat.OptionalCompatGuard;
import net.minecraft.world.item.ItemStack;
import java.lang.reflect.Method;

/** Fixed RS 1.12.4 API, resolved once; failure retains the original ordering. */
public final class RSGridPriorityBridge {
    private static Method getView, canSort, sort, ingredient;
    private static boolean failed;
    static {
        try {
            Class<?> screen = Class.forName("com.refinedmods.refinedstorage.screen.grid.GridScreen");
            getView = screen.getMethod("getView");
            canSort = screen.getMethod("canSort");
            sort = Class.forName("com.refinedmods.refinedstorage.screen.grid.view.IGridView").getMethod("sort");
            ingredient = Class.forName("com.refinedmods.refinedstorage.screen.grid.stack.IGridStack").getMethod("getIngredient");
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) { disable(ex); }
    }
    private RSGridPriorityBridge() { }
    public static boolean available() { return !failed && OptionalCompatGuard.RS.available(); }
    public static boolean owns(Object screen, Object view) {
        if (!available()) return false;
        try { return getView.invoke(screen) == view; }
        catch (ReflectiveOperationException | RuntimeException | LinkageError ex) { disable(ex); return false; }
    }
    public static ItemStack stack(Object entry) {
        if (!available() || entry == null) return ItemStack.EMPTY;
        try { Object value = ingredient.invoke(entry); return value instanceof ItemStack stack ? stack : ItemStack.EMPTY; }
        catch (ReflectiveOperationException | RuntimeException | LinkageError ex) { disable(ex); return ItemStack.EMPTY; }
    }
    public static boolean refresh(Object screen) {
        if (!available()) return false;
        try {
            if (!(Boolean) canSort.invoke(screen)) return false;
            sort.invoke(getView.invoke(screen));
            return true;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) { disable(ex); return false; }
    }
    private static void disable(Throwable ex) {
        OptionalCompatGuard.RS.fail(ex);
        failed = true;
    }
}
