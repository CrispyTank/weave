package weave.loading;

/**
 * Source of original class bytes for the transforming loader.
 *
 * <p>The seam is loader-agnostic: the runner supplies bytes from whatever
 * resource location holds the compiled target (classpath, jar, or in-memory
 * image in a later integration workstream).</p>
 *
 * @since 17
 */
@FunctionalInterface
public interface ClassBytesSource {

    /**
     * Reads the original bytes for a target class.
     *
     * @param internalName JVM internal name (slashes, e.g. {@code com/example/Target})
     * @return the original class bytes; never {@code null}
     * @throws ClassNotFoundException when no bytes exist for the name
     */
    byte[] read(String internalName) throws ClassNotFoundException;
}
