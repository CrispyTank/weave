package weave.intercept;

/**
 * Value-bearing invocation handed to an {@link InterceptorCallback}.
 *
 * <p>{@link InterceptionContext} retains the static call description; this
 * record adds the runtime values available at the hook point: the target
 * instance receiver (null for a static method) and the boxed formal argument
 * values. The receiver is the first positional value only for instance
 * methods; static bindings expose a null receiver.</p>
 *
 * <p>The argument array is defensively copied on construction; the model does
 * not mutate captured values.</p>
 *
 * @param context   static description of the intercepted call
 * @param receiver  target instance receiver, or null for a static method
 * @param arguments boxed formal argument values, in declaration order
 * @since 17
 */
public record InterceptionInvocation(InterceptionContext context,
                                     Object receiver,
                                     Object[] arguments) {

    /**
     * Compact constructor: defensive copy of the argument array.
     *
     * @param context   static description of the intercepted call
     * @param receiver  target instance receiver, or null
     * @param arguments boxed formal argument values
     */
    public InterceptionInvocation {
        arguments = arguments == null ? new Object[0] : arguments.clone();
    }

    /**
     * Returns a formal argument by zero-based index.
     *
     * @param index formal argument index
     * @return the boxed argument value, or null when out of range
     */
    public Object argument(int index) {
        return index >= 0 && index < arguments.length ? arguments[index] : null;
    }
}
