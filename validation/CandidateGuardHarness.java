import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/** Loads the actual candidate gates with no optional target Mod JARs; never starts Minecraft. */
public final class CandidateGuardHarness {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        List<URL> paths = new ArrayList<>();
        paths.add(Path.of(args[0]).toAbsolutePath().toUri().toURL());
        for (String entry : Files.readString(Path.of(args[1])).trim().split("[;\\r\\n]+")) {
            String lower = entry.toLowerCase(java.util.Locale.ROOT);
            if (lower.contains("sophisticated") || lower.contains("projecte-")
                    || lower.contains("appliedenergistics") || lower.contains("refinedstorage")
                    || lower.contains("\\build\\classes\\") || lower.contains("/build/classes/")) continue;
            Path file = Path.of(entry);
            if (Files.isRegularFile(file) && entry.endsWith(".jar")) paths.add(file.toUri().toURL());
        }
        try (var loader = new URLClassLoader(paths.toArray(URL[]::new), ClassLoader.getPlatformClassLoader())) {
            for (String target : List.of("appeng.client.gui.me.common.MEStorageScreen",
                    "com.refinedmods.refinedstorage.screen.grid.GridScreen",
                    "moze_intel.projecte.gameObjs.gui.GUITransmutation",
                    "net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase")) {
                try {
                    Class.forName(target, false, loader);
                    throw new AssertionError("optional target is present: " + target);
                } catch (ClassNotFoundException expected) { }
            }
            var type = Class.forName("dev.circlestar.emihighlightsplus.client.compat.OptionalCompatGuard", true, loader);
            var available = type.getMethod("available");
            var fail = type.getMethod("fail", Throwable.class);
            var classify = type.getMethod("classify", Predicate.class, Object.class);
            Object ae2 = type.getField("AE2").get(null);
            Object rs = type.getField("RS").get(null);
            Object pe = type.getField("PROJECT_E").get(null);
            check((boolean) available.invoke(ae2) && (boolean) available.invoke(rs) && (boolean) available.invoke(pe),
                    "fresh candidate gates must all be active");
            fail.invoke(ae2, new IllegalStateException("VALIDATION: injected AE2 fault"));
            check(!(boolean) available.invoke(ae2) && (boolean) available.invoke(rs) && (boolean) available.invoke(pe),
                    "AE2 fault disabled another integration");
            fail.invoke(rs, new NoClassDefFoundError("VALIDATION: injected RS API fault"));
            check(!(boolean) available.invoke(rs) && (boolean) available.invoke(pe), "RS fault disabled ProjectE");
            Predicate<Object> faulty = value -> { throw new IllegalStateException("VALIDATION: injected ProjectE classification fault"); };
            check(!(boolean) classify.invoke(pe, faulty, new Object()) && !(boolean) available.invoke(pe),
                    "ProjectE classification fault escaped or stayed active");
            System.out.println("PASS: packaged gates initialized without optional Mods; three injected faults stayed local");
        }
    }
}
