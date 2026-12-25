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
    WRAP
}
