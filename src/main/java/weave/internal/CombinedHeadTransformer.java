package weave.internal;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import weave.intercept.HookKind;
import weave.intercept.InterceptorDispatcher;
import weave.registry.InterceptorBinding;
import weave.transform.TransformContext;
import weave.transform.TransformResult;
import weave.transform.Transformer;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Applies all {@link HookKind#HEAD} interceptors bound to the same target method
 * in a single bytecode pass, emitting their callbacks in the declared binding
 * order.
 *
 * <p>The pipeline applies each binding as an independent parser in the general
 * case, and a prepended HEAD callback would otherwise stack at the method head
 * in reverse application order (the later-applied callback ends up first at
 * runtime). Grouping the HEAD callbacks for one method into one visitor emits
 * them in declaration order, so runtime callback order matches the pipeline
 * priority order.</p>
 *
 * <p>This transformer handles HEAD only; CANCEL / RETURN_MODIFY / THROW and the
 * call-site interceptors keep their own transformers.</p>
 *
 * @since 17
 */
public final class CombinedHeadTransformer implements Transformer {

    private static final String DISPATCHER = "weave/intercept/InterceptorDispatcher";

    private final List<InterceptorBinding> bindings;

    /**
     * @param bindings HEAD interceptors bound to the same enclosing method
     */
    public CombinedHeadTransformer(List<InterceptorBinding> bindings) {
        this.bindings = List.copyOf(bindings);
    }

    @Override
    public TransformResult transform(TransformContext context) {
        byte[] bytes = context.bytes();
        ClassReader reader;
        try {
            reader = new ClassReader(bytes);
        } catch (RuntimeException e) {
            return TransformResult.declined(bytes, "unparseable class bytes: " + e.getMessage());
        }

        Set<String> existingMethods = new HashSet<>();
        reader.accept(new ClassVisitor(Opcodes.ASM9) {
            @Override
            public MethodVisitor visitMethod(int access, String name, String descriptor,
                                             String signature, String[] exceptions) {
                existingMethods.add(name + descriptor);
                return null;
            }
        }, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);

        Map<String, List<InterceptorBinding>> byMethod = new LinkedHashMap<>();
        for (InterceptorBinding binding : bindings) {
            String key = binding.methodName() + binding.methodDescriptor();
            if (!existingMethods.contains(key)) {
                return TransformResult.declined(bytes, "target method not found: " + key);
            }
            byMethod.computeIfAbsent(key, k -> new ArrayList<>()).add(binding);
            InterceptorDispatcher.attachTarget(binding.id(), context.targetInternalName());
        }

        SafeClassWriter writer = new SafeClassWriter(reader);
        reader.accept(new ClassVisitor(Opcodes.ASM9, writer) {
            @Override
            public MethodVisitor visitMethod(int access, String name, String descriptor,
                                             String signature, String[] exceptions) {
                MethodVisitor delegate = super.visitMethod(access, name, descriptor,
                        signature, exceptions);
                List<InterceptorBinding> matched =
                        byMethod.getOrDefault(name + descriptor, List.of());
                if (matched.isEmpty()) {
                    return delegate;
                }
                boolean targetIsStatic = (access & Opcodes.ACC_STATIC) != 0;
                return new HeadMethodVisitor(delegate, matched, targetIsStatic, descriptor);
            }
        }, 0);

        return TransformResult.transformed(writer.toByteArray());
    }

    /**
     * Emits every matched HEAD callback at the method entry, in list order.
     */
    private static final class HeadMethodVisitor extends MethodVisitor {

        private final List<InterceptorBinding> matched;
        private final boolean targetIsStatic;
        private final Type[] argTypes;

        HeadMethodVisitor(MethodVisitor delegate, List<InterceptorBinding> matched,
                          boolean targetIsStatic, String methodDescriptor) {
            super(Opcodes.ASM9, delegate);
            this.matched = matched;
            this.targetIsStatic = targetIsStatic;
            this.argTypes = Type.getArgumentTypes(methodDescriptor);
        }

        @Override
        public void visitCode() {
            super.visitCode();
            for (InterceptorBinding binding : matched) {
                emitHead(binding);
            }
        }

        private void emitHead(InterceptorBinding binding) {
            int argSlot = targetIsStatic ? 0 : 1;
            mv.visitLdcInsn(binding.id());
            pushInt(mv, argTypes.length);
            mv.visitTypeInsn(Opcodes.ANEWARRAY, "java/lang/Object");
            int slot = argSlot;
            for (int i = 0; i < argTypes.length; i++) {
                mv.visitInsn(Opcodes.DUP);
                pushInt(mv, i);
                BytecodeSupport.loadArgument(mv, slot, argTypes[i]);
                BytecodeSupport.box(mv, argTypes[i]);
                mv.visitInsn(Opcodes.AASTORE);
                slot += argTypes[i].getSize();
            }
            mv.visitMethodInsn(Opcodes.INVOKESTATIC, DISPATCHER, "onHead",
                    "(Ljava/lang/String;[Ljava/lang/Object;)V", false);
        }
    }

    private static void pushInt(MethodVisitor mv, int value) {
        if (value >= -1 && value <= 5) {
            mv.visitInsn(Opcodes.ICONST_0 + value);
        } else if (value >= Byte.MIN_VALUE && value <= Byte.MAX_VALUE) {
            mv.visitIntInsn(Opcodes.BIPUSH, value);
        } else {
            mv.visitIntInsn(Opcodes.SIPUSH, value);
        }
    }
}
