package weave.registry;

import weave.intercept.HookKind;
import weave.intercept.InterceptorCallback;
import weave.registration.MixinPhase;
import weave.registration.TargetMatcher;

/**
 * A registered interceptor binding: matcher, phase/order, the target method
 * name/descriptor the hook sits on, the hook kind, and the host-side callback.
 *
 * <p>The callback lives in the host that built the framework; generated target
 * bytecode dispatches back through the host-side dispatcher, so the binding
 * does not merge handler code into the target class.</p>
 *
 * @param id               stable registration identity
 * @param matcher          predicate selecting the target types this applies to
 * @param phase            coarse phase relative to target behavior
 * @param order            fine order within the phase; lower applies earlier
 * @param methodName       plain target method name
 * @param methodDescriptor JVM descriptor of the target method
 * @param hookKind         hook position (HEAD / RETURN_MODIFY / CANCEL; WRAP deferred)
 * @param callback         host-side handler
 * @since 17
 */
public record InterceptorBinding(String id,
                                 TargetMatcher matcher,
                                 MixinPhase phase,
                                 int order,
                                 String methodName,
                                 String methodDescriptor,
                                 HookKind hookKind,
                                 InterceptorCallback callback) {
}
