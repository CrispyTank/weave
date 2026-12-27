package weave.intercept;

/**
 * Where an interception hook sits relative to the target method body.
 *
 * <p>Model/contract enum only; it does not place any hook into a method.</p>
 *
 * @since 17
 */
public enum HookKind {

    /** Observes the original arguments before the target body runs. */
    HEAD,

    /** Replaces or modifies the value returned by the target. */
    RETURN_MODIFY,

    /** Prevents the original target body from running at all. */
    CANCEL,

    /** Observes/redirects a nested method call made inside the target. */
    WRAP,

    /**
     * Observes an exception escaping the target body; the callback may swallow it
     * and supply a replacement return, or leave it to be rethrown unchanged.
     */
    THROW,

    /**
     * Redirects an internal method call inside the target body: the matched
     * call is replaced by a generated stub that dispatches to the callback;
     * the callback supplies the replacement return value and the original call
     * is skipped.
     */
    REDIRECT,

    /**
     * Adjusts one argument of an internal method call inside the target body:
     * a generated stub dispatches the matched argument to the callback, then
     * the original call proceeds with the adjusted argument.
     */
    MODIFY_ARG
}
