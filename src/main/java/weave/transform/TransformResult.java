package weave.transform;

/**
 * Outcome of one transformer's {@link Transformer#transform} call.
 *
 * <p>Model/contract record only. When {@code declined} is {@code true}, the
 * transformer chose not to modify the target and {@code bytes} must be the
 * original input bytes unchanged; the later chain observes the unchanged
 * bytes. When {@code declined} is {@code false}, {@code bytes} are the
 * transformed class bytes for this position.</p>
 *
 * @param declined {@code true} if the transformer left the bytes unchanged
 * @param bytes    transformed bytes, or the unchanged original bytes when
 *                 declined
 * @param reason   human-readable note; may be {@code null}
 * @since 17
 */
public record TransformResult(boolean declined, byte[] bytes, String reason) {

    /**
     * Result carrying the original bytes through unchanged (decline).
     *
     * @param originalBytes bytes the transformer received
     * @param reason        decline note; may be {@code null}
     * @return a declined result referencing the original bytes
     */
    public static TransformResult declined(byte[] originalBytes, String reason) {
        return new TransformResult(true, originalBytes, reason);
    }

    /**
     * Result carrying transformed bytes forward down the chain.
     *
     * @param transformedBytes bytes produced by this transformer
     * @return a transformed result
     */
    public static TransformResult transformed(byte[] transformedBytes) {
        return new TransformResult(false, transformedBytes, null);
    }
}
