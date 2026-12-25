package weave.validity;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.Opcodes;

import java.util.ArrayList;
import java.util.List;

/**
 * ASM-backed validity gate: parses the transformed bytes and defines them in a
 * throwaway class loader, collecting any structural or definition failure as
 * ordered reasons. Behavior paths run only after {@link ValidityResult#passed()}
 * is {@code true}.
 *
 * <p>The gate performs an ASM structural parse plus a {@code defineClass} in a
 * throwaway loader; full JVM verifier exercise at first method use is noted as
 * a residual in the W-1.0 findings.</p>
 *
 * @since 17
 */
public final class AsmValidityGate implements ValidityGate {

    @Override
    public ValidityResult validate(byte[] transformedBytes) {
        List<String> reasons = new ArrayList<>();
        if (transformedBytes == null || transformedBytes.length == 0) {
            return ValidityResult.fail(List.of("transformed bytes are empty"));
        }

        ClassReader reader;
        try {
            reader = new ClassReader(transformedBytes);
        } catch (RuntimeException e) {
            return ValidityResult.fail(List.of("class parse failure: " + e.getMessage()));
        }

        try {
            reader.accept(new ClassVisitor(Opcodes.ASM9) {
            }, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
        } catch (RuntimeException e) {
            reasons.add("class structure rejected: " + e.getMessage());
        }

        String binaryName = reader.getClassName().replace('/', '.');
        try {
            ThrowawayLoader loader = new ThrowawayLoader(AsmValidityGate.class.getClassLoader());
            Class<?> defined = loader.define(binaryName, transformedBytes);
            if (defined == null) {
                reasons.add("throwaway loader did not define " + binaryName);
            }
        } catch (Throwable t) {
            reasons.add(t.getClass().getSimpleName() + ": " + t.getMessage());
        }

        return reasons.isEmpty() ? ValidityResult.pass() : ValidityResult.fail(reasons);
    }

    /**
     * Throwaway loader that exposes {@code defineClass} for the gate check.
     */
    private static final class ThrowawayLoader extends ClassLoader {

        ThrowawayLoader(ClassLoader parent) {
            super(parent);
        }

        Class<?> define(String name, byte[] bytes) {
            return defineClass(name, bytes, 0, bytes.length);
        }
    }
}
