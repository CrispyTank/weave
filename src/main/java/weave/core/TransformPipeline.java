package weave.core;

import org.objectweb.asm.ClassReader;
import weave.intercept.HookKind;
import weave.internal.AccessorTransformer;
import weave.internal.CallSiteInterceptorTransformer;
import weave.internal.CombinedHeadTransformer;
import weave.internal.InterceptorTransformer;
import weave.internal.InvokerTransformer;
import weave.registry.AccessorBinding;
import weave.registry.InterceptorBinding;
import weave.registry.InvokerBinding;
import weave.registration.MixinPhase;
import weave.registration.TargetType;
import weave.transform.TransformContext;
import weave.transform.TransformResult;
import weave.transform.Transformer;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Ordered, loader-agnostic transform pipeline.
 *
 * <p>Bindings are matched against the static {@link TargetType} read from the
 * target bytes, then applied in declared phase order ({@code BEFORE_TARGET}
 * before {@code AFTER_TARGET}) and fine order within a phase. Each target is
 * transformed once per load; a declined binding leaves the current bytes
 * unchanged, and a later position observes whatever the earlier position
 * produced. The pipeline itself does not define classes or run the validity
 * gate; the loader and gate own those steps.</p>
 *
 * @since 17
 */
public final class TransformPipeline {

    private final List<AccessorBinding> accessorBindings;
    private final List<InvokerBinding> invokerBindings;
    private final List<InterceptorBinding> interceptorBindings;

    /**
     * @param accessorBindings      registered accessor bindings
     * @param invokerBindings       registered invoker bindings
     * @param interceptorBindings   registered interceptor bindings
     */
    public TransformPipeline(List<AccessorBinding> accessorBindings,
                             List<InvokerBinding> invokerBindings,
                             List<InterceptorBinding> interceptorBindings) {
        this.accessorBindings = List.copyOf(accessorBindings);
        this.invokerBindings = List.copyOf(invokerBindings);
        this.interceptorBindings = List.copyOf(interceptorBindings);
    }

    /**
     * Runs the matched ordered chain over the target bytes.
     *
     * @param internalName JVM internal name of the target
     * @param bytes        original class bytes
     * @param loader       loader the target will be defined under (context reference)
     * @return transformed bytes; unchanged when no binding applies
     */
    public byte[] apply(String internalName, byte[] bytes, ClassLoader loader) {
        // Work on a private copy on every path, so the caller's original array
        // never escapes by reference even when inspection fails.
        byte[] working = bytes.clone();
        TargetType target;
        try {
            target = inspect(working);
        } catch (RuntimeException e) {
            return working;
        }

        List<PipelineEntry> entries = new ArrayList<>();
        for (AccessorBinding binding : accessorBindings) {
            if (binding.matcher().matches(target)) {
                entries.add(new PipelineEntry(binding.phase(), binding.order(),
                        binding.id(), new AccessorTransformer(binding)));
            }
        }
        for (InvokerBinding binding : invokerBindings) {
            if (binding.matcher().matches(target)) {
                entries.add(new PipelineEntry(binding.phase(), binding.order(),
                        binding.id(), new InvokerTransformer(binding)));
            }
        }
        List<InterceptorBinding> headBindings = new ArrayList<>();
        for (InterceptorBinding binding : interceptorBindings) {
            if (!binding.matcher().matches(target)) {
                continue;
            }
            if (binding.isCallSite()) {
                entries.add(new PipelineEntry(binding.phase(), binding.order(), binding.id(),
                        new CallSiteInterceptorTransformer(binding)));
            } else if (binding.hookKind() == HookKind.HEAD) {
                // HEAD callbacks are grouped by target method so the combined
                // visitor emits them in declared order in a single pass.
                headBindings.add(binding);
            } else {
                entries.add(new PipelineEntry(binding.phase(), binding.order(), binding.id(),
                        new InterceptorTransformer(binding)));
            }
        }
        // Sort the grouped HEAD bindings with the same phase/order/id rule as the
        // chain, so the combined visitor emits callbacks in the deterministic
        // pipeline order rather than the concurrent registration order.
        headBindings.sort(Comparator
                .comparingInt((InterceptorBinding b) -> b.phase().ordinal())
                .thenComparingInt(InterceptorBinding::order)
                .thenComparing(InterceptorBinding::id));
        Map<String, List<InterceptorBinding>> headGroups = new LinkedHashMap<>();
        for (InterceptorBinding binding : headBindings) {
            String key = binding.methodName() + binding.methodDescriptor();
            headGroups.computeIfAbsent(key, k -> new ArrayList<>()).add(binding);
        }
        for (List<InterceptorBinding> group : headGroups.values()) {
            InterceptorBinding representative = group.get(0);
            String joinedIds = group.stream().map(InterceptorBinding::id)
                    .reduce((a, b) -> a + "," + b).orElse(representative.id());
            entries.add(new PipelineEntry(representative.phase(), representative.order(),
                    joinedIds, new CombinedHeadTransformer(group)));
        }

        // Third tie-break: stable registration ID, so bindings with equal phase
        // and order always resolve to a deterministic order regardless of the
        // order in which concurrent registrations reached the list.
        entries.sort(Comparator
                .comparingInt((PipelineEntry e) -> e.phase().ordinal())
                .thenComparingInt(PipelineEntry::order)
                .thenComparing(PipelineEntry::id));

        // Every transformer produces fresh bytes; the working copy is the
        // original caller's bytes cloned at the top of this method.
        byte[] current = working;
        int position = 0;
        for (PipelineEntry entry : entries) {
            TransformContext context = new TransformContext(internalName, current, position, loader);
            TransformResult result = entry.transformer().transform(context);
            if (!result.declined()) {
                current = result.bytes();
            }
            position++;
        }
        return current;
    }

    /**
     * Reads the static target description from the class bytes.
     *
     * @param bytes class bytes
     * @return target type description
     */
    public static TargetType inspect(byte[] bytes) {
        ClassReader reader = new ClassReader(bytes);
        return new TargetType(reader.getClassName(), reader.getSuperName());
    }

    private record PipelineEntry(MixinPhase phase, int order, String id,
                                 Transformer transformer) {
    }
}
