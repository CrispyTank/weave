package weave.internal;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import weave.core.GeneratedMemberNames;
import weave.intercept.HookKind;
import weave.intercept.InterceptorDispatcher;
import weave.registry.InterceptorBinding;
import weave.transform.TransformContext;
import weave.transform.TransformResult;
import weave.transform.Transformer;

import java.util.HashSet;
import java.util.Set;

/**
 * ASM-backed transformer for call-site interceptors ({@link HookKind#REDIRECT}
 * and {@link HookKind#MODIFY_ARG}).
 *
 * <p>For each matched internal call inside the enclosing target method, a generated
 * <em>static</em> synthetic stub on the target class carries the call shape; the
 * matched invocation in the body is rewritten to invoke that stub statically.
 * The stub dispatches to the host-side dispatcher: a redirect stub returns the
 * callback's replacement and skips the original call, while a modify-argument
 * stub adjusts one matched argument and then calls the original target.</p>
 *
 * <p>The stub is always static. For an original instance call, the original
 * receiver is passed to the stub as an explicit first parameter rather than
 * bound to the stub's {@code this}; this keeps the receiver on the operand
 * stack type-compatible even when the receiver is not an instance of the target
 * class (an external-object call). A static call carries no receiver parameter.
 * No body-local slot splicing is required.</p>
 *
 * @since 17
 */
public final class CallSiteInterceptorTransformer implements Transformer {

    private static final String DISPATCHER = "weave/intercept/InterceptorDispatcher";

    private final InterceptorBinding binding;

    /**
     * @param binding call-site interceptor binding
     */
    public CallSiteInterceptorTransformer(InterceptorBinding binding) {
        this.binding = binding;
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

        String enclosingKey = binding.methodName() + binding.methodDescriptor();
        if (!existingMethods.contains(enclosingKey)) {
            return TransformResult.declined(bytes, "enclosing method not found: " + enclosingKey);
        }
        if (binding.callDescriptor() == null) {
            return TransformResult.declined(bytes, "call descriptor missing for call-site hook");
        }
        Type[] callArgs = Type.getArgumentTypes(binding.callDescriptor());
        if (binding.hookKind() == HookKind.MODIFY_ARG
                && (binding.callArgIndex() < 0 || binding.callArgIndex() >= callArgs.length)) {
            return TransformResult.declined(bytes,
                    "MODIFY_ARG argument index out of range: " + binding.callArgIndex());
        }
        if (binding.hookKind() == HookKind.REDIRECT && binding.callArgIndex() != -1) {
            return TransformResult.declined(bytes, "REDIRECT must leave callArgIndex unset");
        }

        String stubName = GeneratedMemberNames.qualify(stubBaseName(binding));

        InterceptorDispatcher.attachTarget(binding.id(), context.targetInternalName());

        String owner = reader.getClassName();
        SafeClassWriter writer = new SafeClassWriter(reader);
        CallSiteVisitor visitor = new CallSiteVisitor();
        reader.accept(new ClassVisitor(Opcodes.ASM9, writer) {
            @Override
            public MethodVisitor visitMethod(int access, String name, String descriptor,
                                             String signature, String[] exceptions) {
                MethodVisitor delegate = super.visitMethod(access, name, descriptor,
                        signature, exceptions);
                if (name.equals(binding.methodName())
                        && descriptor.equals(binding.methodDescriptor())) {
                    return new EnclosingMethodVisitor(delegate, binding, owner, stubName, visitor);
                }
                return delegate;
            }

            @Override
            public void visitEnd() {
                if (!unsupportedInterface(visitor)) {
                    emitStub(this.cv, owner, visitor);
                }
                super.visitEnd();
            }
        }, 0);

        if (!visitor.matched()) {
            return TransformResult.declined(bytes,
                    "matched internal call not found: " + binding.callOwner() + "."
                            + binding.callName() + binding.callDescriptor());
        }
        if (unsupportedInterface(visitor)) {
            return TransformResult.declined(bytes,
                    "MODIFY_ARG does not yet support interface calls");
        }
        if (existingMethods.contains(stubName + stubDescriptor(visitor.isInstanceCall()))) {
            return TransformResult.declined(bytes, "generated stub already exists: " + stubName);
        }
        return TransformResult.transformed(writer.toByteArray());
    }

    private boolean unsupportedInterface(CallSiteVisitor visitor) {
        return binding.hookKind() == HookKind.MODIFY_ARG
                && visitor.originalOpcode() == Opcodes.INVOKEINTERFACE;
    }

    private static String stubBaseName(InterceptorBinding binding) {
        String kind = binding.hookKind() == HookKind.REDIRECT ? "red" : "arg";
        return kind + "$" + binding.id();
    }

    /**
     * The static stub descriptor: an instance call prepends the original receiver
     * as an explicit first parameter; a static call keeps the original descriptor.
     *
     * @param instanceCall whether the original matched call is an instance call
     * @return JVM descriptor of the generated static stub
     */
    private String stubDescriptor(boolean instanceCall) {
        Type returnType = Type.getReturnType(binding.callDescriptor());
        Type[] originalArgs = Type.getArgumentTypes(binding.callDescriptor());
        if (!instanceCall) {
            return Type.getMethodDescriptor(returnType, originalArgs);
        }
        Type receiver = Type.getObjectType(binding.callOwner());
        Type[] stubArgs = new Type[originalArgs.length + 1];
        stubArgs[0] = receiver;
        System.arraycopy(originalArgs, 0, stubArgs, 1, originalArgs.length);
        return Type.getMethodDescriptor(returnType, stubArgs);
    }

    /**
     * Records facts observed in the enclosing method body so the emitted stub
     * matches the original call's static/instance shape.
     */
    private static final class CallSiteVisitor {
        private boolean matched;
        private int originalOpcode;

        CallSiteVisitor() {
            this.matched = false;
            this.originalOpcode = -1;
        }

        void recordMatch(int opcode) {
            if (!matched) {
                matched = true;
                originalOpcode = opcode;
            }
        }

        boolean matched() {
            return matched;
        }

        boolean isInstanceCall() {
            return originalOpcode != Opcodes.INVOKESTATIC;
        }

        int originalOpcode() {
            return originalOpcode;
        }
    }

    private static final class EnclosingMethodVisitor extends MethodVisitor {

        private final InterceptorBinding binding;
        private final String targetOwner;
        private final String stubName;
        private final CallSiteVisitor facts;

        EnclosingMethodVisitor(MethodVisitor delegate, InterceptorBinding binding,
                               String targetOwner, String stubName, CallSiteVisitor facts) {
            super(Opcodes.ASM9, delegate);
            this.binding = binding;
            this.targetOwner = targetOwner;
            this.stubName = stubName;
            this.facts = facts;
        }

        @Override
        public void visitMethodInsn(int opcode, String owner, String name, String descriptor,
                                    boolean isInterface) {
            boolean matches = owner.equals(binding.callOwner())
                    && name.equals(binding.callName())
                    && descriptor.equals(binding.callDescriptor());
            if (matches) {
                facts.recordMatch(opcode);
                boolean instanceCall = opcode != Opcodes.INVOKESTATIC;
                String stubDescriptor = stubDescriptorFor(binding, instanceCall);
                // The stub is a synthetic static method on the target class; the
                // receiver (if any) stays on the stack as an explicit first argument.
                super.visitMethodInsn(Opcodes.INVOKESTATIC, targetOwner, stubName,
                        stubDescriptor, false);
                return;
            }
            super.visitMethodInsn(opcode, owner, name, descriptor, isInterface);
        }

        private static String stubDescriptorFor(InterceptorBinding binding, boolean instanceCall) {
            Type returnType = Type.getReturnType(binding.callDescriptor());
            Type[] originalArgs = Type.getArgumentTypes(binding.callDescriptor());
            if (!instanceCall) {
                return Type.getMethodDescriptor(returnType, originalArgs);
            }
            Type receiver = Type.getObjectType(binding.callOwner());
            Type[] stubArgs = new Type[originalArgs.length + 1];
            stubArgs[0] = receiver;
            System.arraycopy(originalArgs, 0, stubArgs, 1, originalArgs.length);
            return Type.getMethodDescriptor(returnType, stubArgs);
        }
    }

    private void emitStub(ClassVisitor cv, String owner, CallSiteVisitor facts) {
        Type[] callArgs = Type.getArgumentTypes(binding.callDescriptor());
        Type returnType = Type.getReturnType(binding.callDescriptor());
        boolean instanceCall = facts.isInstanceCall();
        String stubName = GeneratedMemberNames.qualify(stubBaseName(binding));

        MethodVisitor mv = cv.visitMethod(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC,
                stubName, stubDescriptor(instanceCall), null, null);
        mv.visitCode();

        if (binding.hookKind() == HookKind.REDIRECT) {
            emitRedirectStub(mv, callArgs, returnType, instanceCall);
        } else {
            emitModifyArgStub(mv, callArgs, facts.originalOpcode(), instanceCall);
        }
        BytecodeSupport.emitReturn(mv, returnType);
        mv.visitMaxs(0, 0);
        mv.visitEnd();
    }

    private void emitRedirectStub(MethodVisitor mv, Type[] callArgs, Type returnType,
                                  boolean instanceCall) {
        int receiverCount = instanceCall ? 1 : 0;
        int total = callArgs.length + receiverCount;
        mv.visitLdcInsn(binding.id());
        pushInt(mv, total);
        mv.visitTypeInsn(Opcodes.ANEWARRAY, "java/lang/Object");

        int arrayIndex = 0;
        if (instanceCall) {
            mv.visitInsn(Opcodes.DUP);
            pushInt(mv, arrayIndex++);
            mv.visitVarInsn(Opcodes.ALOAD, 0);
            mv.visitInsn(Opcodes.AASTORE);
        }
        int slot = instanceCall ? 1 : 0;
        for (Type arg : callArgs) {
            mv.visitInsn(Opcodes.DUP);
            pushInt(mv, arrayIndex++);
            BytecodeSupport.loadArgument(mv, slot, arg);
            BytecodeSupport.box(mv, arg);
            mv.visitInsn(Opcodes.AASTORE);
            slot += arg.getSize();
        }

        mv.visitMethodInsn(Opcodes.INVOKESTATIC, DISPATCHER, "onRedirect",
                "(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/Object;", false);
        if (returnType.getSort() != Type.VOID) {
            BytecodeSupport.unbox(mv, returnType);
        }
    }

    private void emitModifyArgStub(MethodVisitor mv, Type[] callArgs,
                                   int originalOpcode, boolean instanceCall) {
        int slot = instanceCall ? 1 : 0;
        if (instanceCall) {
            mv.visitVarInsn(Opcodes.ALOAD, 0);
        }
        for (int i = 0; i < callArgs.length; i++) {
            Type arg = callArgs[i];
            if (i == binding.callArgIndex()) {
                mv.visitLdcInsn(binding.id());
                BytecodeSupport.pushReceiverArgsArray(mv, !instanceCall, false, callArgs);
                BytecodeSupport.loadArgument(mv, slot, arg);
                BytecodeSupport.box(mv, arg);
                mv.visitMethodInsn(Opcodes.INVOKESTATIC, DISPATCHER, "onModifyArg",
                        "(Ljava/lang/String;[Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;", false);
                BytecodeSupport.unbox(mv, arg);
            } else {
                BytecodeSupport.loadArgument(mv, slot, arg);
            }
            slot += arg.getSize();
        }

        int invokeOpcode = switch (originalOpcode) {
            case Opcodes.INVOKESTATIC, Opcodes.INVOKESPECIAL, Opcodes.INVOKEVIRTUAL -> originalOpcode;
            default -> throw new IllegalStateException(
                    "MODIFY_ARG does not yet support interface calls: " + originalOpcode);
        };
        mv.visitMethodInsn(invokeOpcode, binding.callOwner(), binding.callName(),
                binding.callDescriptor(), false);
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
