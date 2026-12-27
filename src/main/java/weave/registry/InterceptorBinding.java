package weave.registry;

import weave.intercept.HookKind;
import weave.intercept.InterceptorCallback;
import weave.registration.MixinPhase;
import weave.registration.TargetMatcher;

/**
 * A registered interceptor binding: matcher, phase/order, the target method
 * name/descriptor the hook sits on, the hook kind, and the host-side callback.
 *
 * <p>For {@link HookKind#REDIRECT} and {@link HookKind#MODIFY_ARG} the binding
 * additionally identifies the matched internal call: {@code callOwner},
 * {@code callName}, {@code callDescriptor} and, for {@code MODIFY_ARG}, the
 * zero-based {@code callArgIndex}. The call-target fields are {@code null} /
 * {@code -1} for method-level hooks (HEAD / RETURN_MODIFY / CANCEL / THROW).</p>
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
 * @param hookKind         hook position
 * @param callback         host-side handler
 * @param callOwner        internal-call declaring class internal name, or null
 * @param callName         internal-call method name, or null
 * @param callDescriptor   internal-call JVM descriptor, or null
 * @param callArgIndex     zero-based matched argument index for MODIFY_ARG, or -1
 * @since 17
 */
public record InterceptorBinding(String id,
                                 TargetMatcher matcher,
                                 MixinPhase phase,
                                 int order,
                                 String methodName,
                                 String methodDescriptor,
                                 HookKind hookKind,
                                 InterceptorCallback callback,
                                 String callOwner,
                                 String callName,
                                 String callDescriptor,
                                 int callArgIndex) {

    /**
     * Compact constructor: rejects empty identity and normalizes a missing
     * call-target descriptor to an unset argument index.
     */
    public InterceptorBinding {
        if (id == null || id.isEmpty()) {
            throw new IllegalArgumentException("binding id must not be empty");
        }
        if (callDescriptor == null) {
            callArgIndex = -1;
        }
    }

    /**
     * Builds a method-level binding (HEAD / RETURN_MODIFY / CANCEL / THROW) with
     * no matched internal call.
     *
     * @param id               stable registration identity
     * @param matcher          predicate selecting the target types
     * @param phase            coarse phase relative to target behavior
     * @param order            fine order within the phase
     * @param methodName       plain target method name
     * @param methodDescriptor JVM descriptor of the target method
     * @param hookKind         method-level hook position
     * @param callback         host-side handler
     * @return the method-level binding
     */
    public static InterceptorBinding of(String id, TargetMatcher matcher, MixinPhase phase,
                                        int order, String methodName, String methodDescriptor,
                                        HookKind hookKind, InterceptorCallback callback) {
        return new InterceptorBinding(id, matcher, phase, order, methodName, methodDescriptor,
                hookKind, callback, null, null, null, -1);
    }

    /**
     * @return {@code true} when this binding matches an internal call inside the
     *         target method rather than wrapping the method body itself
     */
    public boolean isCallSite() {
        return hookKind == HookKind.REDIRECT || hookKind == HookKind.MODIFY_ARG;
    }
}
