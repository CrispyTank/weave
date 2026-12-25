package weave.registration;

/**
 * Predicate deciding whether a registered mixin applies to a target type.
 *
 * <p>Model/contract interface only. An implementation supplied in a later
 * workstream evaluates the rule against a loaded target; the model itself does
 * not match anything. A matcher returning {@code false} leaves the target
 * unmodified by that registration.</p>
 *
 * @since 17
 */
@FunctionalInterface
public interface TargetMatcher {

    /**
     * Evaluates the matching rule against the described target type.
     *
     * @param target static description of the candidate target type
     * @return {@code true} if the registration applies to this target type
     */
    boolean matches(TargetType target);
}
