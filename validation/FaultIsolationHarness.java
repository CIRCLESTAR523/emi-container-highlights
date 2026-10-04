import dev.circlestar.emihighlightsplus.client.compat.CompatibilityCircuitBreaker;
import dev.circlestar.emihighlightsplus.client.rsforge.RSRequiredEntryCache;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/** Runs against production helpers with Java 17; does not require Minecraft or change Gradle tests. */
public final class FaultIsolationHarness {
    private static int checks;
    private record Entry(int id) { }

    private static void check(boolean condition, String message) {
        checks++;
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        AtomicInteger reports = new AtomicInteger();
        var ae2 = new CompatibilityCircuitBreaker(failure -> reports.incrementAndGet());
        var rs = new CompatibilityCircuitBreaker(failure -> reports.incrementAndGet());
        var pe = new CompatibilityCircuitBreaker(failure -> reports.incrementAndGet());
        var fault = new IllegalStateException("injected EH failure");
        check(!ae2.classify(value -> { throw fault; }, "entry"), "runtime failure must fall back");
        check(!ae2.available() && rs.available() && pe.available(), "failure must be integration-local");
        ae2.fail(fault);
        check(reports.get() == 1, "repeated failure must be reported once");
        check(!ae2.classify(value -> { throw new AssertionError("disabled callback ran"); }, "entry"),
                "disabled integration must not call EH classifier");
        check(!rs.classify(value -> { throw new NoClassDefFoundError("injected optional API"); }, "entry"),
                "optional linkage failure must fall back");
        check(!rs.available() && pe.available(), "linkage failure must not disable ProjectE");
        pe.fail(new InvocationTargetException(fault));
        check(!pe.available() && reports.get() == 3, "reflected failure must disable only its owner");

        var fatalGuard = new CompatibilityCircuitBreaker(failure -> { throw new AssertionError("fatal was swallowed"); });
        OutOfMemoryError fatal = new OutOfMemoryError("injected fatal; no memory is exhausted");
        try {
            fatalGuard.fail(new InvocationTargetException(fatal));
            throw new AssertionError("reflected VM error was swallowed");
        } catch (OutOfMemoryError actual) { check(actual == fatal, "preserve fatal error identity"); }
        try {
            fatalGuard.fail(new ExceptionInInitializerError(fatal));
            throw new AssertionError("initializer VM error was swallowed");
        } catch (OutOfMemoryError actual) { check(actual == fatal, "preserve initializer fatal identity"); }
        ThreadDeath death = new ThreadDeath();
        try {
            fatalGuard.fail(new InvocationTargetException(death));
            throw new AssertionError("thread shutdown was swallowed");
        } catch (ThreadDeath actual) { check(actual == death, "preserve thread shutdown"); }
        check(fatalGuard.available(), "fatal errors must not be treated as compatibility failures");

        // Exercise the real lazy cache across a failure: keep previous classifications immutable.
        AtomicInteger sortReports = new AtomicInteger();
        AtomicInteger classifications = new AtomicInteger();
        var sortGuard = new CompatibilityCircuitBreaker(failure -> sortReports.incrementAndGet());
        var cache = new RSRequiredEntryCache();
        List<Entry> entries = new ArrayList<>();
        for (int i = 0; i < 512; i++) entries.add(new Entry(i));
        Comparator<Object> original = Comparator.comparingInt(value -> ((Entry) value).id());
        var comparator = cache.comparator(new Object(), original, value -> sortGuard.classify(entry -> {
            classifications.incrementAndGet();
            int id = ((Entry) entry).id();
            if (id == 13) throw fault;
            return id % 3 == 0;
        }, value), entries);
        int beforeFailure = comparator.compare(entries.get(0), entries.get(1));
        comparator.compare(entries.get(13), entries.get(7));
        check(!sortGuard.available() && sortReports.get() == 1, "lazy classification fault must stop its integration");
        check(comparator.compare(entries.get(0), entries.get(1)) == beforeFailure,
                "failure must not switch an in-flight comparator's relation");
        List<Entry> sorted = new ArrayList<>(entries);
        sorted.sort(comparator);
        List<Entry> repeated = new ArrayList<>(entries);
        repeated.sort(comparator);
        check(sorted.equals(repeated), "sorting must remain repeatable after failure");
        check(classifications.get() <= entries.size(), "do not repeatedly call classifier after failure");
        for (Entry a : entries.subList(0, 24)) {
            for (Entry b : entries.subList(0, 24)) {
                check(Integer.signum(comparator.compare(a, b)) == -Integer.signum(comparator.compare(b, a)),
                        "antisymmetry after failure");
                for (Entry c : entries.subList(0, 24)) {
                    if (comparator.compare(a, b) <= 0 && comparator.compare(b, c) <= 0)
                        check(comparator.compare(a, c) <= 0, "transitivity after failure");
                }
            }
        }
        var next = cache.comparator(new Object(), original,
                value -> sortGuard.classify(entry -> { throw new AssertionError("disabled classifier ran"); }, value), entries);
        sorted.sort(next);
        check(sorted.equals(entries), "next classification snapshot must preserve original order when disabled");
        var nativeFailure = new IllegalArgumentException("injected upstream comparator failure");
        var nativeComparator = cache.comparator(new Object(), (left, right) -> { throw nativeFailure; },
                value -> false, entries);
        try {
            nativeComparator.compare(entries.get(0), entries.get(1));
            throw new AssertionError("upstream comparator failure was swallowed");
        } catch (IllegalArgumentException actual) {
            check(actual == nativeFailure, "do not reclassify native Mod failures as EH classification failures");
        }
        System.out.println("PASS: " + checks + " assertions; local failure, one warning, lazy sort consistency, native/fatal propagation");
    }
}
