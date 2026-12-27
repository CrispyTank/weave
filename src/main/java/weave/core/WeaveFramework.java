package weave.core;

import org.objectweb.asm.Type;
import weave.accessor.AccessorDescriptor;
import weave.intercept.HookKind;
import weave.intercept.InterceptionContext;
import weave.intercept.InterceptorCallback;
import weave.intercept.InterceptorDispatcher;
import weave.invoker.InvokerDescriptor;
import weave.loading.ClassBytesSource;
import weave.loading.TransformingClassLoader;
import weave.registry.AccessorBinding;
import weave.registry.InterceptorBinding;
import weave.registry.InvokerBinding;
import weave.registration.MixinPhase;
import weave.registration.TargetMatcher;
import weave.validity.AsmValidityGate;
import weave.validity.ValidityGate;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Public facade/registry for the 1.0 reusable pipeline.
 *
 * <p>Bindings are registered against a {@link TargetMatcher} and descriptors;
 * the facade hands the ordered {@link TransformPipeline} to a
 * {@link TransformingClassLoader}. Adding a new target requires new descriptors
 * and a matcher, not edits to the transformer internals.</p>
 *
 * <p>Concurrency: registration lists are {@link CopyOnWriteArrayList}s, so
 * concurrent {@code register(...)} calls cannot interleave on the underlying
 * array. {@link #pipeline()} publishes immutable {@link List#copyOf} snapshots;
 * phase-then-order resolution runs on that snapshot and is visible to all
 * threads. The facade holds no other shared mutable state.</p>
 *
 * @since 17
 */
public final class WeaveFramework {

    private final List<AccessorBinding> accessorBindings = new CopyOnWriteArrayList<>();
    private final List<InvokerBinding> invokerBindings = new CopyOnWriteArrayList<>();
    private final List<InterceptorBinding> interceptorBindings = new CopyOnWriteArrayList<>();
    private final ValidityGate gate = new AsmValidityGate();

    /**
     * Registers an accessor binding.
     *
     * @param id                  stable registration identity
     * @param matcher             target type matcher
     * @param phase               coarse phase
     * @param order               fine order within phase
     * @param descriptor          field/location/role descriptor
     * @param generatedMethodName plain accessor method name to generate
     */
    public void registerAccessor(String id, TargetMatcher matcher, MixinPhase phase, int order,
                                 AccessorDescriptor descriptor, String generatedMethodName) {
        accessorBindings.add(new AccessorBinding(id, matcher, phase, order, descriptor,
                generatedMethodName));
    }

    /**
     * Registers an invoker binding.
     *
     * @param id                  stable registration identity
     * @param matcher             target type matcher
     * @param phase               coarse phase
     * @param order               fine order within phase
     * @param descriptor          method/location/descriptor/exception marker
     * @param generatedMethodName plain invoker method name to generate
     */
    public void registerInvoker(String id, TargetMatcher matcher, MixinPhase phase, int order,
                                InvokerDescriptor descriptor, String generatedMethodName) {
        invokerBindings.add(new InvokerBinding(id, matcher, phase, order, descriptor,
                generatedMethodName));
    }

    /**
     * Registers an interceptor binding and wires its callback into the
     * host-side dispatcher.
     *
     * @param id               stable registration identity
     * @param matcher          target type matcher
     * @param phase            coarse phase
     * @param order            fine order within phase
     * @param methodName       plain target method name
     * @param methodDescriptor JVM descriptor of the target method
     * @param hookKind         HEAD / RETURN_MODIFY / CANCEL; WRAP declines
     * @param callback         host-side handler
     */
    public void registerInterceptor(String id, TargetMatcher matcher, MixinPhase phase, int order,
                                    String methodName, String methodDescriptor, HookKind hookKind,
                                    InterceptorCallback callback) {
        interceptorBindings.add(InterceptorBinding.of(id, matcher, phase, order, methodName,
                methodDescriptor, hookKind, callback));
        List<String> argumentDescriptors = Arrays.stream(Type.getArgumentTypes(methodDescriptor))
                .map(Type::getDescriptor)
                .toList();
        InterceptionContext context = new InterceptionContext(null, methodName, methodDescriptor,
                hookKind, argumentDescriptors);
        InterceptorDispatcher.register(id, context, callback);
    }

    /**
     * Registers a call-site interceptor (REDIRECT or MODIFY_ARG): an internal
     * call matched by owner/name/descriptor inside the target method.
     *
     * @param id               stable registration identity
     * @param matcher          predicate selecting the target types
     * @param phase            coarse phase relative to target behavior
     * @param order            fine order within the phase
     * @param methodName       enclosing target method name
     * @param methodDescriptor enclosing target method descriptor
     * @param hookKind         {@link HookKind#REDIRECT} or {@link HookKind#MODIFY_ARG}
     * @param callOwner        internal-call declaring class internal name
     * @param callName         internal-call method name
     * @param callDescriptor    internal-call JVM descriptor
     * @param callArgIndex     zero-based matched argument index for MODIFY_ARG, or -1
     * @param callback         host-side handler
     */
    public void registerCallInterceptor(String id, TargetMatcher matcher, MixinPhase phase,
                                        int order, String methodName, String methodDescriptor,
                                        HookKind hookKind, String callOwner, String callName,
                                        String callDescriptor, int callArgIndex,
                                        InterceptorCallback callback) {
        interceptorBindings.add(new InterceptorBinding(id, matcher, phase, order, methodName,
                methodDescriptor, hookKind, callback, callOwner, callName, callDescriptor,
                callArgIndex));
        List<String> argumentDescriptors = Arrays.stream(Type.getArgumentTypes(methodDescriptor))
                .map(Type::getDescriptor)
                .toList();
        InterceptionContext context = new InterceptionContext(null, methodName, methodDescriptor,
                hookKind, argumentDescriptors);
        InterceptorDispatcher.register(id, context, callback);
    }

    /**
     * Total number of registered bindings across all three kinds.
     *
     * @return registered binding count
     */
    public int registrationCount() {
        return accessorBindings.size() + invokerBindings.size() + interceptorBindings.size();
    }

    /**
     * Builds the ordered transform pipeline from an immutable snapshot of the
     * current bindings.
     *
     * @return pipeline over the registered bindings
     */
    public TransformPipeline pipeline() {
        return new TransformPipeline(List.copyOf(accessorBindings),
                List.copyOf(invokerBindings), List.copyOf(interceptorBindings));
    }

    /**
     * Returns the validity gate used before behavior paths run.
     *
     * @return validity gate
     */
    public ValidityGate validityGate() {
        return gate;
    }

    /**
     * Creates a transforming loader bound to the current pipeline and gate.
     *
     * @param parent         parent class loader
     * @param source         original class bytes source
     * @param ownedPrefixes  binary-name prefixes this loader defines itself
     * @return the transforming loader
     */
    public TransformingClassLoader createLoader(ClassLoader parent, ClassBytesSource source,
                                                String... ownedPrefixes) {
        return new TransformingClassLoader(parent, pipeline(), gate, source, ownedPrefixes);
    }
}
