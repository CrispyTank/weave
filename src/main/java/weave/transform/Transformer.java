package weave.transform;

/**
 * Contract for one class-file transformer in the ordered pipeline.
 *
 * <p>Model/contract interface only. A working implementation supplied in
 * W-004 reads {@link TransformContext#bytes()} and returns either transformed
 * bytes or a declined result that leaves the input bytes unchanged. The model
 * makes no promise that any implementation here rewrites a class; this method
 * has not been executed against a real target.</p>
 *
 * <p>Semantics the pipeline is expected to honor (per contract):</p>
 * <ul>
 *   <li>each registered transformer sees the target once per class load;</li>
 *   <li>a declined transformer leaves the original bytes unchanged;</li>
 *   <li>a later transformer observes what the earlier position produced.</li>
 * </ul>
 *
 * @since 17
 */
@FunctionalInterface
public interface Transformer {

    /**
     * Applies this transformer to the ordered context.
     *
     * @param context current chain position and target bytes
     * @return the transformed-or-declined result; never {@code null}
     */
    TransformResult transform(TransformContext context);
}
