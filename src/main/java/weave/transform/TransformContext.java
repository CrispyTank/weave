package weave.transform;

/**
 * Ordered per-position context handed to one {@link Transformer} in the chain.
 *
 * <p>Model/contract record only. The chain runs once per class load (the
 * framework guarantees the target bytes are not transformed a second time on
 * the same load). A transformer receives whatever bytes the earlier position
 * in the chain produced; {@code chainPosition} is the zero-based index of this
 * transformer within that ordered chain.</p>
 *
 * @param targetInternalName JVM internal name of the target class
 * @param bytes              current class bytes at this chain position
 * @param chainPosition      zero-based position of this transformer in the order
 * @param classLoader        loader the target is being defined under (model
 *                           reference only; not inspected here)
 * @since 17
 */
public record TransformContext(String targetInternalName,
                               byte[] bytes,
                               int chainPosition,
                               ClassLoader classLoader) {
}
