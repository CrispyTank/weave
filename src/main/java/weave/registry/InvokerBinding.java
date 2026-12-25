package weave.registry;

import weave.invoker.InvokerDescriptor;
import weave.registration.MixinPhase;
import weave.registration.TargetMatcher;

/**
 * A registered invoker binding: matcher, phase/order, the descriptor of the
 * private method to wrap, and the plain name of the invoker method generated
 * onto the target.
 *
 * @param id                  stable registration identity
 * @param matcher             predicate selecting the target types this applies to
 * @param phase               coarse phase relative to target behavior
 * @param order               fine order within the phase; lower applies earlier
 * @param descriptor          method/location/descriptor/exception marker
 * @param generatedMethodName plain name of the invoker method to generate
 * @since 17
 */
public record InvokerBinding(String id,
                             TargetMatcher matcher,
                             MixinPhase phase,
                             int order,
                             InvokerDescriptor descriptor,
                             String generatedMethodName) {
}
