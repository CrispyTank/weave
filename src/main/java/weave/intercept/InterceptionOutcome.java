package weave.intercept;

/**
 * Result returned by an {@link InterceptorCallback}: whether the original
 * body should be cancelled, and whether the return value was replaced.
 *
 * <p>Model/contract record only. The {@code modifiedReturn} value is an
 * opaque reference the model does not inspect; a working implementation in
 * W-004 validates it against the target return type.</p>
 *
 * @param cancelOriginal    {@code true} to prevent the original body from
 *                          running
 * @param returnModified    {@code true} when {@link #modifiedReturn()}
 *                          replaces the target's returned value
 * @param modifiedReturn    replacement return value; meaningful only when
 *                          {@code returnModified} is {@code true}
 * @since 17
 */
public record InterceptionOutcome(boolean cancelOriginal,
                                  boolean returnModified,
                                  Object modifiedReturn) {

    /**
     * Outcome that leaves the original body and return value untouched.
     *
     * @return a pass-through outcome
     */
    public static InterceptionOutcome passThrough() {
        return new InterceptionOutcome(false, false, null);
    }

    /**
     * Outcome that cancels the original target body.
     *
     * @return a cancel outcome
     */
    public static InterceptionOutcome cancel() {
        return new InterceptionOutcome(true, false, null);
    }

    /**
     * Outcome that replaces the returned value.
     *
     * @param modifiedReturn replacement return value
     * @return a return-modify outcome
     */
    public static InterceptionOutcome modifyReturn(Object modifiedReturn) {
        return new InterceptionOutcome(false, true, modifiedReturn);
    }
}
