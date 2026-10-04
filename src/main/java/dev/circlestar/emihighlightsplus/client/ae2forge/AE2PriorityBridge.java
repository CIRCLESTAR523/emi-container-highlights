package dev.circlestar.emihighlightsplus.client.ae2forge;

import dev.circlestar.emihighlightsplus.client.compat.OptionalCompatGuard;
import net.minecraft.world.item.ItemStack;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** Four fixed, cached API members; never scans registries or arbitrary members. */
public final class AE2PriorityBridge {
    private static Field repo;
    private static Method updateView;
    private static Method getWhat;
    private static Method displayStack;
    private static boolean failed;
    static {
        try {
            repo = Class.forName("appeng.client.gui.me.common.MEStorageScreen").getDeclaredField("repo");
            repo.setAccessible(true);
            updateView = Class.forName("appeng.client.gui.me.common.Repo").getMethod("updateView");
            getWhat = Class.forName("appeng.menu.me.common.GridInventoryEntry").getMethod("getWhat");
            displayStack = Class.forName("appeng.api.stacks.AEKey").getMethod("wrapForDisplayOrFilter");
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) { disable(ex); }
    }
    private AE2PriorityBridge() { }
    public static boolean available() { return !failed && OptionalCompatGuard.AE2.available(); }
    public static boolean owns(Object screen, Object repository) {
        if (!available()) return false;
        try { return repo.get(screen) == repository; }
        catch (ReflectiveOperationException | RuntimeException | LinkageError ex) { disable(ex); return false; }
    }
    public static ItemStack stack(Object entry) {
        if (!available() || entry == null) return ItemStack.EMPTY;
        try { return (ItemStack) displayStack.invoke(getWhat.invoke(entry)); }
        catch (ReflectiveOperationException | RuntimeException | LinkageError ex) { disable(ex); return ItemStack.EMPTY; }
    }
    public static void refresh(Object screen) {
        if (!available()) return;
        try { updateView.invoke(repo.get(screen)); }
        catch (ReflectiveOperationException | RuntimeException | LinkageError ex) { disable(ex); }
    }
    private static void disable(Throwable ex) {
        OptionalCompatGuard.AE2.fail(ex);
        failed = true;
    }
}
