package weave.validity;

import java.util.List;

/**
 * Pass/fail outcome of a post-transform validity check, with ordered reasons.
 *
 * <p>Model/contract record only. When {@code passed} is {@code false},
 * {@link #reasons()} lists what failed; a working gate in W-004 populates
 * these from the verifier or a bytecode library.</p>
 *
 * @param passed  {@code true} if the transformed bytes are structurally valid
 * @param reasons ordered failure reasons; empty when passed
 * @since 17
 */
public record ValidityResult(boolean passed, List<String> reasons) {

    /**
     * A passing result with no reasons.
     *
     * @return a passing validity result
     */
    public static ValidityResult pass() {
        return new ValidityResult(true, List.of());
    }

    /**
     * A failing result carrying the reported reasons.
     *
     * @param reasons failure reasons; must be non-empty
     * @return a failing validity result
     */
    public static ValidityResult fail(List<String> reasons) {
        return new ValidityResult(false, List.copyOf(reasons));
    }
}
