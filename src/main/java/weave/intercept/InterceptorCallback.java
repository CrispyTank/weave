package weave.intercept;

/**
 * Callback shape a supplied interception handler implements.
 *
 * <p>The handler receives an {@link InterceptionInvocation} carrying the static
 * {@link InterceptionContext} plus the runtime receiver and boxed arguments
 * available at the hook point, and returns an {@link InterceptionOutcome}.
 * It does not run against a real Minecraft target in this tree; the sandbox
 * synthetic target exercises the seam in the demo runner.</p>
 *
 * @since 17
 */
@FunctionalInterface
public interface InterceptorCallback {

    /**
     * Handles the intercepted call.
     *
     * @param invocation static description plus receiver and argument values
     * @return the handler outcome; never {@code null}
     */
    InterceptionOutcome handle(InterceptionInvocation invocation);
}
