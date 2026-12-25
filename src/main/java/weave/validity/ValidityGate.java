package weave.validity;

/**
 * Validity gate run on transformed bytes before any behavior assertion for
 * that target.
 *
 * <p>Model/contract interface only. The ordering rule this gate enforces by
 * contract: behavior assertions for a target run only after its gate result
 * {@link ValidityResult#passed()} is {@code true}; a failing gate halts the
 * later behavior checks for that target rather than exercising invalid bytes.
 * No verification is performed by this interface in the current tree.</p>
 *
 * @since 17
 */
@FunctionalInterface
public interface ValidityGate {

    /**
     * Checks the transformed class bytes for structural/verifier validity.
     *
     * @param transformedBytes bytes produced by the transform pipeline
     * @return pass/fail result with reasons; never {@code null}
     */
    ValidityResult validate(byte[] transformedBytes);
}
