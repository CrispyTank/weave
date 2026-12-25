package weave.internal;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import weave.accessor.AccessorDescriptor;
import weave.accessor.AccessorRole;
import weave.core.GeneratedMemberNames;
import weave.descriptor.MemberLocation;
import weave.registry.AccessorBinding;
import weave.transform.TransformContext;
import weave.transform.TransformResult;
import weave.transform.Transformer;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * ASM-backed transformer that generates a getter or setter accessor method
 * onto the target class for the field named in the binding's descriptor.
 *
 * <p>The field's JVM type is resolved from the target class bytes; the
 * transformer does not hardcode the field type or the target class. A field
 * absent from the target, or a generated method name already present, makes
 * the transformer decline and leave the bytes unchanged.</p>
 *
 * @since 17
 */
public final class AccessorTransformer implements Transformer {

    private final AccessorBinding binding;

    /**
     * @param binding accessor binding to apply
     */
    public AccessorTransformer(AccessorBinding binding) {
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

        Map<String, String> fields = new HashMap<>();
        Set<String> existingMethods = new HashSet<>();
        reader.accept(new ClassVisitor(Opcodes.ASM9) {
            @Override
            public FieldVisitor visitField(int access, String name, String descriptor,
                                           String signature, Object value) {
                fields.put(name, descriptor);
                return null;
            }

            @Override
            public MethodVisitor visitMethod(int access, String name, String descriptor,
                                             String signature, String[] exceptions) {
                existingMethods.add(name + descriptor);
                return null;
            }
        }, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);

        AccessorDescriptor descriptor = binding.descriptor();
        String fieldDesc = fields.get(descriptor.fieldName());
        if (fieldDesc == null) {
            return TransformResult.declined(bytes,
                    "field not found: " + descriptor.fieldName());
        }
        String genName = GeneratedMemberNames.qualify(binding.generatedMethodName());
        String methodKey = genName
                + (descriptor.role() == AccessorRole.GETTER ? "()" + fieldDesc : "(" + fieldDesc + ")V");
        if (existingMethods.contains(methodKey)) {
            return TransformResult.declined(bytes,
                    "generated method already exists: " + genName);
        }

        String owner = reader.getClassName();
        SafeClassWriter writer = new SafeClassWriter(reader);
        reader.accept(new ClassVisitor(Opcodes.ASM9, writer) {
            @Override
            public void visitEnd() {
                emitAccessor(this.cv, owner, fieldDesc);
                super.visitEnd();
            }
        }, 0);

        return TransformResult.transformed(writer.toByteArray());
    }

    private void emitAccessor(ClassVisitor cv, String owner, String fieldDesc) {
        AccessorDescriptor descriptor = binding.descriptor();
        Type fieldType = Type.getType(fieldDesc);
        boolean isStatic = descriptor.location() == MemberLocation.STATIC;
        String genName = GeneratedMemberNames.qualify(binding.generatedMethodName());

        int access = Opcodes.ACC_PUBLIC | (isStatic ? Opcodes.ACC_STATIC : 0);
        if (descriptor.role() == AccessorRole.GETTER) {
            String methodDesc = "()" + fieldDesc;
            MethodVisitor mv = cv.visitMethod(access, genName, methodDesc, null, null);
            mv.visitCode();
            if (isStatic) {
                mv.visitFieldInsn(Opcodes.GETSTATIC, owner, descriptor.fieldName(), fieldDesc);
            } else {
                mv.visitVarInsn(Opcodes.ALOAD, 0);
                mv.visitFieldInsn(Opcodes.GETFIELD, owner, descriptor.fieldName(), fieldDesc);
            }
            BytecodeSupport.emitReturn(mv, fieldType);
            mv.visitMaxs(0, 0);
            mv.visitEnd();
        } else {
            String methodDesc = "(" + fieldDesc + ")V";
            MethodVisitor mv = cv.visitMethod(access, genName, methodDesc, null, null);
            mv.visitCode();
            int loadOp = switch (fieldType.getSort()) {
                case Type.LONG -> Opcodes.LLOAD;
                case Type.FLOAT -> Opcodes.FLOAD;
                case Type.DOUBLE -> Opcodes.DLOAD;
                case Type.ARRAY, Type.OBJECT -> Opcodes.ALOAD;
                default -> Opcodes.ILOAD;
            };
            if (isStatic) {
                mv.visitVarInsn(loadOp, 0);
                mv.visitFieldInsn(Opcodes.PUTSTATIC, owner, descriptor.fieldName(), fieldDesc);
            } else {
                mv.visitVarInsn(Opcodes.ALOAD, 0);
                mv.visitVarInsn(loadOp, 1);
                mv.visitFieldInsn(Opcodes.PUTFIELD, owner, descriptor.fieldName(), fieldDesc);
            }
            mv.visitInsn(Opcodes.RETURN);
            mv.visitMaxs(0, 0);
            mv.visitEnd();
        }
    }
}
