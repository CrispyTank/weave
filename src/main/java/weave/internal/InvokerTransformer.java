package weave.internal;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import weave.core.GeneratedMemberNames;
import weave.descriptor.MemberLocation;
import weave.invoker.InvokerDescriptor;
import weave.registry.InvokerBinding;
import weave.transform.TransformContext;
import weave.transform.TransformResult;
import weave.transform.Transformer;

import java.util.HashSet;
import java.util.Set;

/**
 * ASM-backed transformer that generates an invoker method onto the target
 * class which calls the private instance/static method named in the binding
 * descriptor, preserving the argument passing and return type.
 *
 * <p>The target method's existence is verified against the target bytes; an
 * absent method, or a generated name already present, declines the binding.
 * The {@code propagateExceptions} marker is recorded on the descriptor; in
 * 1.0 the generated method calls the target directly so exceptions propagate
 * per the JVM's normal call semantics.</p>
 *
 * @since 17
 */
public final class InvokerTransformer implements Transformer {

    private final InvokerBinding binding;

    /**
     * @param binding invoker binding to apply
     */
    public InvokerTransformer(InvokerBinding binding) {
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

        InvokerDescriptor descriptor = binding.descriptor();
        Set<String> methods = new HashSet<>();
        reader.accept(new ClassVisitor(Opcodes.ASM9) {
            @Override
            public MethodVisitor visitMethod(int access, String name, String methodDesc,
                                             String signature, String[] exceptions) {
                methods.add(name + methodDesc);
                return null;
            }
        }, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);

        if (!methods.contains(descriptor.methodName() + descriptor.descriptor())) {
            return TransformResult.declined(bytes,
                    "target method not found: " + descriptor.methodName() + descriptor.descriptor());
        }
        String genName = GeneratedMemberNames.qualify(binding.generatedMethodName());
        if (methods.contains(genName + descriptor.descriptor())) {
            return TransformResult.declined(bytes,
                    "generated method already exists: " + genName);
        }

        String owner = reader.getClassName();
        SafeClassWriter writer = new SafeClassWriter(reader);
        reader.accept(new ClassVisitor(Opcodes.ASM9, writer) {
            @Override
            public void visitEnd() {
                emitInvoker(this.cv, owner);
                super.visitEnd();
            }
        }, 0);

        return TransformResult.transformed(writer.toByteArray());
    }

    private void emitInvoker(ClassVisitor cv, String owner) {
        InvokerDescriptor descriptor = binding.descriptor();
        Type[] argTypes = Type.getArgumentTypes(descriptor.descriptor());
        Type returnType = Type.getReturnType(descriptor.descriptor());
        boolean isStatic = descriptor.location() == MemberLocation.STATIC;
        int invokeOpcode = isStatic ? Opcodes.INVOKESTATIC : Opcodes.INVOKESPECIAL;

        int access = Opcodes.ACC_PUBLIC | (isStatic ? Opcodes.ACC_STATIC : 0);
        String genName = GeneratedMemberNames.qualify(binding.generatedMethodName());
        MethodVisitor mv = cv.visitMethod(access, genName,
                descriptor.descriptor(), null, null);
        mv.visitCode();

        int slot = isStatic ? 0 : 1;
        if (!isStatic) {
            mv.visitVarInsn(Opcodes.ALOAD, 0);
        }
        for (Type arg : argTypes) {
            BytecodeSupport.loadArgument(mv, slot, arg);
            slot += arg.getSize();
        }
        mv.visitMethodInsn(invokeOpcode, owner, descriptor.methodName(),
                descriptor.descriptor(), false);
        BytecodeSupport.emitReturn(mv, returnType);
        mv.visitMaxs(0, 0);
        mv.visitEnd();
    }
}
