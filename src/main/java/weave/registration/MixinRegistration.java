package weave.registration;

/**
 * A registered mixin binding: which matcher selects target types, in which
 * phase and relative order it applies, and an identity for the registration.
 *
 * <p>Model/contract record only. The registration is a declarative description;
 * nothing is installed into a class loader and no target bytes are rewritten
 * here. The {@code order} value orders registrations within a phase: lower
 * values apply earlier.</p>
 *
 * @param id      stable identity of this registration (non-empty)
 * @param matcher predicate selecting the target types this applies to
 * @param phase   coarse phase relative to the target's own behavior
 * @param order   fine order within the phase; lower applies earlier
 * @since 17
 */
public record MixinRegistration(String id,
                                TargetMatcher matcher,
                                MixinPhase phase,
                                int order) {
}
