package weave.loading;

/**
 * Hook by which a transformer/agent binds to a target class loader before
 * the target class is first loaded.
 *
 * <p>Model/contract interface only. A working implementation in W-004 registers
 * its transformer against the supplied loader; this interface does not attach
 * to any loader in the current tree.</p>
 *
 * @since 17
 */
@FunctionalInterface
public interface LoaderHook {

    /**
     * Registers the transform pipeline against the given loader.
     *
     * @param classLoader loader to bind to; never {@code null}
     */
    void register(ClassLoader classLoader);
}
