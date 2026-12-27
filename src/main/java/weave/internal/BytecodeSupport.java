package weave.internal;

import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Type;

/**
 * Shared bytecode emit helpers for the ASM-backed transformers.
 *
 * <p>These helpers are descriptor-driven: they operate on {@link Type}
 * descriptors parsed from the target, not on a hardcoded target class.</p>
 *
 * @since 17
 */
final class BytecodeSupport {

    private BytecodeSupport() {
    }

    /**
     * Pushes the JVM default value for the given return type onto the stack.
     *
     * @param mv         method visitor receiving the instructions
     * @param returnType return type descriptor
     */
    static void pushDefaultReturn(MethodVisitor mv, Type returnType) {
        switch (returnType.getSort()) {
            case Type.VOID -> mv.visitInsn(org.objectweb.asm.Opcodes.RETURN);
            case Type.BOOLEAN, Type.BYTE, Type.SHORT, Type.CHAR, Type.INT -> mv.visitInsn(
                    org.objectweb.asm.Opcodes.ICONST_0);
            case Type.LONG -> mv.visitInsn(org.objectweb.asm.Opcodes.LCONST_0);
            case Type.FLOAT -> mv.visitInsn(org.objectweb.asm.Opcodes.FCONST_0);
            case Type.DOUBLE -> mv.visitInsn(org.objectweb.asm.Opcodes.DCONST_0);
            default -> mv.visitInsn(org.objectweb.asm.Opcodes.ACONST_NULL);
        }
    }

    /**
     * Emits the return instruction matching the given type.
     *
     * @param mv         method visitor
     * @param returnType return type descriptor
     */
    static void emitReturn(MethodVisitor mv, Type returnType) {
        int opcode = switch (returnType.getSort()) {
            case Type.VOID -> org.objectweb.asm.Opcodes.RETURN;
            case Type.BOOLEAN, Type.BYTE, Type.SHORT, Type.CHAR, Type.INT ->
                    org.objectweb.asm.Opcodes.IRETURN;
            case Type.LONG -> org.objectweb.asm.Opcodes.LRETURN;
            case Type.FLOAT -> org.objectweb.asm.Opcodes.FRETURN;
            case Type.DOUBLE -> org.objectweb.asm.Opcodes.DRETURN;
            default -> org.objectweb.asm.Opcodes.ARETURN;
        };
        mv.visitInsn(opcode);
    }

    /**
     * Boxes a primitive value currently on the stack; reference types pass
     * through untouched.
     *
     * @param mv method visitor
     * @param t  descriptor of the value on the stack
     */
    static void box(MethodVisitor mv, Type t) {
        String wrapper;
        String desc;
        switch (t.getSort()) {
            case Type.INT -> {
                wrapper = "java/lang/Integer";
                desc = "(I)Ljava/lang/Integer;";
            }
            case Type.LONG -> {
                wrapper = "java/lang/Long";
                desc = "(J)Ljava/lang/Long;";
            }
            case Type.FLOAT -> {
                wrapper = "java/lang/Float";
                desc = "(F)Ljava/lang/Float;";
            }
            case Type.DOUBLE -> {
                wrapper = "java/lang/Double";
                desc = "(D)Ljava/lang/Double;";
            }
            case Type.BOOLEAN -> {
                wrapper = "java/lang/Boolean";
                desc = "(Z)Ljava/lang/Boolean;";
            }
            case Type.BYTE -> {
                wrapper = "java/lang/Byte";
                desc = "(B)Ljava/lang/Byte;";
            }
            case Type.CHAR -> {
                wrapper = "java/lang/Character";
                desc = "(C)Ljava/lang/Character;";
            }
            case Type.SHORT -> {
                wrapper = "java/lang/Short";
                desc = "(S)Ljava/lang/Short;";
            }
            default -> {
                return;
            }
        }
        mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKESTATIC, wrapper, "valueOf", desc, false);
    }

    /**
     * Unboxes a wrapper/object currently on the stack to the given primitive
     * type; reference types are cast to their internal name instead.
     *
     * @param mv method visitor
     * @param t  target descriptor
     */
    static void unbox(MethodVisitor mv, Type t) {
        switch (t.getSort()) {
            case Type.INT -> {
                castNumber(mv);
                callNumber(mv, "intValue", "()I");
            }
            case Type.LONG -> {
                castNumber(mv);
                callNumber(mv, "longValue", "()J");
            }
            case Type.FLOAT -> {
                castNumber(mv);
                callNumber(mv, "floatValue", "()F");
            }
            case Type.DOUBLE -> {
                castNumber(mv);
                callNumber(mv, "doubleValue", "()D");
            }
            case Type.BYTE -> {
                castNumber(mv);
                callNumber(mv, "byteValue", "()B");
            }
            case Type.SHORT -> {
                castNumber(mv);
                callNumber(mv, "shortValue", "()S");
            }
            case Type.CHAR -> {
                castNumber(mv);
                callNumber(mv, "charValue", "()C");
            }
            case Type.BOOLEAN -> {
                mv.visitTypeInsn(org.objectweb.asm.Opcodes.CHECKCAST, "java/lang/Boolean");
                mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKEVIRTUAL, "java/lang/Boolean",
                        "booleanValue", "()Z", false);
            }
            case Type.ARRAY -> mv.visitTypeInsn(
                    org.objectweb.asm.Opcodes.CHECKCAST, t.getInternalName());
            default -> {
                if (t.getSort() == Type.OBJECT) {
                    mv.visitTypeInsn(org.objectweb.asm.Opcodes.CHECKCAST, t.getInternalName());
                }
            }
        }
    }

    private static void castNumber(MethodVisitor mv) {
        mv.visitTypeInsn(org.objectweb.asm.Opcodes.CHECKCAST, "java/lang/Number");
    }

    private static void callNumber(MethodVisitor mv, String name, String desc) {
        mv.visitMethodInsn(org.objectweb.asm.Opcodes.INVOKEVIRTUAL, "java/lang/Number",
                name, desc, false);
    }

    /**
     * Loads a method argument from its local slot, applying the correct load
     * opcode for the type.
     *
     * @param mv    method visitor
     * @param slot  local variable slot
     * @param t     argument descriptor
     */
    static void loadArgument(MethodVisitor mv, int slot, Type t) {
        int opcode = switch (t.getSort()) {
            case Type.LONG -> org.objectweb.asm.Opcodes.LLOAD;
            case Type.FLOAT -> org.objectweb.asm.Opcodes.FLOAD;
            case Type.DOUBLE -> org.objectweb.asm.Opcodes.DLOAD;
            case Type.ARRAY, Type.OBJECT -> org.objectweb.asm.Opcodes.ALOAD;
            default -> org.objectweb.asm.Opcodes.ILOAD;
        };
        mv.visitVarInsn(opcode, slot);
    }

    /**
     * Builds an {@code Object[]} whose element 0 is the target instance receiver
     * (null for a static method or an uninitialized constructor) and elements
     * 1..n are the boxed formal arguments in declaration order; leaves the array
     * reference on the stack.
     *
     * <p>A constructor receiver cannot be captured at the entry hook: the JVM
     * verifier treats {@code this} as uninitialized there, so it may not be boxed
     * into an array; the receiver slot is left null for {@code <init>}.</p>
     *
     * @param mv             method visitor
     * @param targetIsStatic whether the target method is static
     * @param isConstructor  whether the target method is {@code <init>}
     * @param argTypes       formal argument descriptors
     */
    static void pushReceiverArgsArray(MethodVisitor mv, boolean targetIsStatic,
                                      boolean isConstructor, Type[] argTypes) {
        int len = 1 + argTypes.length;
        pushInt(mv, len);
        mv.visitTypeInsn(org.objectweb.asm.Opcodes.ANEWARRAY, "java/lang/Object");
        // element 0: receiver (this for instance, null for static / constructor)
        mv.visitInsn(org.objectweb.asm.Opcodes.DUP);
        pushInt(mv, 0);
        if (targetIsStatic || isConstructor) {
            mv.visitInsn(org.objectweb.asm.Opcodes.ACONST_NULL);
        } else {
            mv.visitVarInsn(org.objectweb.asm.Opcodes.ALOAD, 0);
        }
        mv.visitInsn(org.objectweb.asm.Opcodes.AASTORE);
        int slot = targetIsStatic ? 0 : 1;
        for (int i = 0; i < argTypes.length; i++) {
            mv.visitInsn(org.objectweb.asm.Opcodes.DUP);
            pushInt(mv, i + 1);
            loadArgument(mv, slot, argTypes[i]);
            box(mv, argTypes[i]);
            mv.visitInsn(org.objectweb.asm.Opcodes.AASTORE);
            slot += argTypes[i].getSize();
        }
    }

    private static void pushInt(MethodVisitor mv, int value) {
        if (value >= -1 && value <= 5) {
            mv.visitInsn(org.objectweb.asm.Opcodes.ICONST_0 + value);
        } else if (value >= Byte.MIN_VALUE && value <= Byte.MAX_VALUE) {
            mv.visitIntInsn(org.objectweb.asm.Opcodes.BIPUSH, value);
        } else {
            mv.visitIntInsn(org.objectweb.asm.Opcodes.SIPUSH, value);
        }
    }
}
