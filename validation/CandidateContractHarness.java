import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.zip.ZipFile;

/** Checks the packaged candidate, preserving accepted injection contracts and shared functionality. */
public final class CandidateContractHarness {
    private static final String ROOT = "dev/circlestar/emihighlightsplus/";
    private static int checks;
    private static void check(boolean value, String message) {
        checks++;
        if (!value) throw new AssertionError(message);
    }
    private static byte[] bytes(ZipFile jar, String name) throws Exception {
        var entry = jar.getEntry(ROOT + name + ".class");
        check(entry != null, "Missing packaged class: " + name);
        try (var stream = jar.getInputStream(entry)) { return stream.readAllBytes(); }
    }
    private static ClassNode node(ZipFile jar, String name) throws Exception {
        var result = new ClassNode();
        new ClassReader(bytes(jar, name)).accept(result, 0);
        return result;
    }
    private static String canonical(Object value) {
        if (value instanceof AnnotationNode annotation)
            return annotation.desc + canonical(annotation.values);
        if (value instanceof List<?> list)
            return list.stream().map(CandidateContractHarness::canonical).toList().toString();
        if (value instanceof String[] strings) return Arrays.toString(strings);
        return String.valueOf(value);
    }
    private static Map<String, String> injections(ClassNode node) {
        Map<String, String> result = new TreeMap<>();
        for (MethodNode method : node.methods) {
            if (method.visibleAnnotations == null) continue;
            for (AnnotationNode annotation : method.visibleAnnotations) {
                if (annotation.desc.startsWith("Lorg/spongepowered/asm/mixin/injection/"))
                    result.put(method.name + method.desc + annotation.desc, canonical(annotation.values));
            }
        }
        return result;
    }
    private static void guarded(ZipFile jar, String owner, String methodName, String integration) throws Exception {
        MethodNode method = node(jar, owner).methods.stream().filter(m -> m.name.equals(methodName))
                .findFirst().orElseThrow();
        check(method.tryCatchBlocks.stream().anyMatch(block -> "java/lang/RuntimeException".equals(block.type)),
                owner + " " + methodName + " must catch EH runtime failure");
        check(method.tryCatchBlocks.stream().anyMatch(block -> "java/lang/LinkageError".equals(block.type)),
                owner + " " + methodName + " must catch optional API linkage failure");
        boolean guard = false, failure = false;
        for (var instruction : method.instructions) {
            if (instruction instanceof FieldInsnNode field && field.getOpcode() == Opcodes.GETSTATIC
                    && field.owner.equals(ROOT + "client/compat/OptionalCompatGuard")) {
                check(field.name.equals(integration), "wrong integration gate in " + owner + " " + methodName);
                guard = true;
            }
            if (instruction instanceof MethodInsnNode call && call.owner.equals(ROOT + "client/compat/OptionalCompatGuard")
                    && call.name.equals("fail")) failure = true;
        }
        check(guard && failure, "missing local failure gate: " + owner + " " + methodName);
    }
    public static void main(String[] args) throws Exception {
        try (var current = new ZipFile(Path.of(args[0]).toFile()); var previous = new ZipFile(Path.of(args[1]).toFile())) {
            for (String type : List.of("AE2HighlightMixin", "AE2RepoPriorityMixin", "RSGridScreenMixin",
                    "RSGridViewPriorityMixin", "RSGridHighlightMixin", "ProjectETransmutationPriorityMixin")) {
                String name = "client/compatforge/" + type;
                var oldNode = node(previous, name);
                var newNode = node(current, name);
                check(injections(oldNode).equals(injections(newNode)), "accepted injection contract changed: " + type);
                check(canonical(oldNode.invisibleAnnotations).equals(canonical(newNode.invisibleAnnotations)),
                        "target annotation changed: " + type);
            }
            check(injections(node(previous, "client/emi/mixin/EmiPlayerInventoryMixin"))
                    .equals(injections(node(current, "client/emi/mixin/EmiPlayerInventoryMixin"))),
                    "EMI source filter injection contract changed");
            for (String name : List.of("client/compatforge/OptionalCompatMixinPlugin", "client/ClientHighlightHandler",
                    "client/HighlightRenderer", "client/SophisticatedStorageClientCompat",
                    "client/adapter/SophisticatedStorageAdapter", "client/emi/EmiRequiredIngredientProvider",
                    "client/emi/EmiInventorySourceFilter"))
                check(Arrays.equals(bytes(previous, name), bytes(current, name)), "unrelated/shared code changed: " + name);
            guarded(current, "client/compatforge/AE2HighlightMixin", "eh$highlight", "AE2");
            guarded(current, "client/compatforge/AE2HighlightMixin", "eh$refreshPriority", "AE2");
            guarded(current, "client/compatforge/AE2RepoPriorityMixin", "eh$priority", "AE2");
            guarded(current, "client/compatforge/RSGridScreenMixin", "eh$rsRefresh", "RS");
            guarded(current, "client/compatforge/RSGridHighlightMixin", "eh$rsHighlight", "RS");
            guarded(current, "client/compatforge/RSGridViewPriorityMixin", "eh$observeFullSnapshot", "RS");
            guarded(current, "client/compatforge/RSGridViewPriorityMixin", "eh$requiredFirst", "RS");
            guarded(current, "client/compatforge/ProjectETransmutationPriorityMixin", "eh$updatePriority", "PROJECT_E");
            guarded(current, "client/compatforge/ProjectETransmutationPriorityMixin", "eh$requiredFirst", "PROJECT_E");
            guarded(current, "client/projecteforge/ProjectEForgePriorityController", "onClientTick", "PROJECT_E");
            guarded(current, "client/projecteforge/ProjectEClientCompat", "lambda$initialize$0", "PROJECT_E");
            guarded(current, "client/ClientBootstrap", "lambda$initialize$0", "PROJECT_E");
            check(current.getEntry(ROOT + "client/compat/CompatibilityCircuitBreaker.class") != null, "missing breaker");
            check(current.getEntry(ROOT + "client/compat/OptionalCompatGuard.class") != null, "missing integration gates");
            check(current.stream().noneMatch(entry -> entry.getName().endsWith(".jar")
                    || entry.getName().startsWith("validation/") || entry.getName().contains("FaultIsolationHarness")),
                    "third-party JAR or validation source/classes packaged");
        }
        System.out.println("PASS: " + checks + " candidate contract assertions; accepted injections, unchanged shared code, local guards");
    }
}
