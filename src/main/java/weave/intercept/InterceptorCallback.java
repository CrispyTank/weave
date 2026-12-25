package weave.intercept;

/**
 * Callback shape a supplied interception handler implements.
 *
 * <p>Model/contract functional interface only. A working implementation in
 * W-004 observes the {@link InterceptionContext} and returns an
 * {@link InterceptionOutcome}; this interface has no executed implementation
 * in the current tree and does not run against a real target call.</p>
 *
 * @since 17
 */
@FunctionalInterface
public interface InterceptorCallback {

    /**
     * Handles the intercepted call described by the context.
     *
     * @param context static description of the intercepted call
     * @return the handler outcome; never {@code null}
     */
    InterceptionOutcome handle(InterceptionContext context);
}
