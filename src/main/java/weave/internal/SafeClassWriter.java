package weave.internal;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;

/**
 * {@link ClassWriter} configured for the 1.0 sandbox: frames are computed
 * automatically, and common-superclass resolution does not delegate to
 * {@link Class#forName} (which would force host class loading inside the
 * transforming loader). The generated methods in this pipeline merge only
 * reference types that resolve to {@code java/lang/Object} in the synthetic
 * target; any unresolved pair falls back to {@code Object} rather than
 * loading a class.
 *
 * @since 17
 */
final class SafeClassWriter extends ClassWriter {

    /**
     * Creates a writer seeded from the reader so unchanged members are copied
     * through with their original constants.
     *
     * @param reader class reader over the input bytes
     */
    SafeClassWriter(ClassReader reader) {
        super(reader, ClassWriter.COMPUTE_FRAMES);
    }

    @Override
    protected String getCommonSuperClass(String type1, String type2) {
        if (type1.equals(type2)) {
            return type1;
        }
        return "java/lang/Object";
    }
}
