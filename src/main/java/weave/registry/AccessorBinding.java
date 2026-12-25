package weave.registry;

import weave.accessor.AccessorDescriptor;
import weave.registration.MixinPhase;
import weave.registration.TargetMatcher;

/**
 * A registered accessor binding: which matcher selects the target type, in which
 * phase/order it applies, the descriptor of the field to expose, and the plain
 * name of the accessor method generated onto the target.
 *
 * <p>The binding is descriptor-driven: the generated member name and the field
 * descriptor are recorded here; the transformer resolves the field's JVM type
 * from the target class bytes rather than hardcoding a particular target.</p>
 *
 * @param id                 stable registration identity
 * @param matcher            predicate selecting the target types this applies to
 * @param phase              coarse phase relative to target behavior
 * @param order              fine order within the phase; lower applies earlier
 * @param descriptor         field/location/role descriptor
 * @param generatedMethodName plain name of the accessor method to generate
 * @since 17
 */
public record AccessorBinding(String id,
                              TargetMatcher matcher,
                              MixinPhase phase,
                              int order,
                              AccessorDescriptor descriptor,
                              String generatedMethodName) {
}
