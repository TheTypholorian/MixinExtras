package com.llamalad7.mixinextras.sugar.impl;

import org.objectweb.asm.Handle;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.*;
import org.objectweb.asm.tree.analysis.AnalyzerException;
import org.objectweb.asm.tree.analysis.Interpreter;
import org.spongepowered.asm.util.asm.ASM;

import java.util.List;

import static org.objectweb.asm.Opcodes.*;

@SuppressWarnings("DuplicateBranchesInSwitch")
public class JumpInterpreter extends Interpreter<JumpValue> {
    public JumpInterpreter() {
        super(ASM.API_VERSION);
    }

    protected JumpInterpreter(int api) {
        super(api);
    }

    @Override
    public JumpValue newValue(final Type type) {
        if (type == null) {
            return new JumpValue(null);
        }

        switch (type.getSort()) {
            case Type.VOID:
                return null;
            case Type.BOOLEAN:
            case Type.CHAR:
            case Type.BYTE:
            case Type.SHORT:
                return new JumpValue(Type.INT_TYPE);
            default:
                return new JumpValue(type);
        }
    }

    @Override
    public JumpValue newOperation(final AbstractInsnNode insn) {
        switch (insn.getOpcode()) {
            case ACONST_NULL:
                return newValue(Type.getObjectType("null"));
            case ICONST_M1:
            case ICONST_0:
            case ICONST_1:
            case ICONST_2:
            case ICONST_3:
            case ICONST_4:
            case ICONST_5:
                return new JumpValue(Type.INT_TYPE);
            case LCONST_0:
            case LCONST_1:
                return new JumpValue(Type.LONG_TYPE);
            case FCONST_0:
            case FCONST_1:
            case FCONST_2:
                return new JumpValue(Type.FLOAT_TYPE);
            case DCONST_0:
            case DCONST_1:
                return new JumpValue(Type.DOUBLE_TYPE);
            case BIPUSH:
            case SIPUSH:
                return new JumpValue(Type.INT_TYPE);
            case LDC:
                Object cst = ((LdcInsnNode) insn).cst;
                if (cst instanceof Integer) {
                    return new JumpValue(Type.INT_TYPE);
                } else if (cst instanceof Float) {
                    return new JumpValue(Type.FLOAT_TYPE);
                } else if (cst instanceof Long) {
                    return new JumpValue(Type.LONG_TYPE);
                } else if (cst instanceof Double) {
                    return new JumpValue(Type.DOUBLE_TYPE);
                } else if (cst instanceof String) {
                    return newValue(Type.getObjectType("java/lang/String"));
                } else if (cst instanceof Type) {
                    int sort = ((Type) cst).getSort();
                    if (sort == Type.OBJECT || sort == Type.ARRAY) {
                        return newValue(Type.getObjectType("java/lang/Class"));
                    } else if (sort == Type.METHOD) {
                        return newValue(Type
                                .getObjectType("java/lang/invoke/MethodType"));
                    } else {
                        throw new IllegalArgumentException("Illegal LDC constant "
                                + cst);
                    }
                } else if (cst instanceof Handle) {
                    return newValue(Type
                            .getObjectType("java/lang/invoke/MethodHandle"));
                } else {
                    throw new IllegalArgumentException("Illegal LDC constant "
                            + cst);
                }
            case JSR:
                return new JumpValue(Type.VOID_TYPE);
            case GETSTATIC:
                return newValue(Type.getType(((FieldInsnNode) insn).desc));
            case NEW:
                return newValue(Type.getObjectType(((TypeInsnNode) insn).desc));
            default:
                throw new Error("Internal error.");
        }
    }

    @Override
    public JumpValue copyOperation(final AbstractInsnNode insn, final JumpValue value) {
        return value;
    }

    @Override
    public JumpValue unaryOperation(final AbstractInsnNode insn, final JumpValue value) throws AnalyzerException {
        switch (insn.getOpcode()) {
            case INEG:
            case IINC:
            case L2I:
            case F2I:
            case D2I:
            case I2B:
            case I2C:
            case I2S:
                return new JumpValue(Type.INT_TYPE);
            case FNEG:
            case I2F:
            case L2F:
            case D2F:
                return new JumpValue(Type.FLOAT_TYPE);
            case LNEG:
            case I2L:
            case F2L:
            case D2L:
                return new JumpValue(Type.LONG_TYPE);
            case DNEG:
            case I2D:
            case L2D:
            case F2D:
                return new JumpValue(Type.DOUBLE_TYPE);
            case IFEQ:
            case IFNE:
            case IFLT:
            case IFGE:
            case IFGT:
            case IFLE:
            case TABLESWITCH:
            case LOOKUPSWITCH:
            case IRETURN:
            case LRETURN:
            case FRETURN:
            case DRETURN:
            case ARETURN:
            case PUTSTATIC:
                return null;
            case GETFIELD:
                value.usedAs(Type.getObjectType(((FieldInsnNode) insn).owner));
                return newValue(Type.getType(((FieldInsnNode) insn).desc));
            case NEWARRAY:
                switch (((IntInsnNode) insn).operand) {
                    case T_BOOLEAN:
                        return newValue(Type.getType("[Z"));
                    case T_CHAR:
                        return newValue(Type.getType("[C"));
                    case T_BYTE:
                        return newValue(Type.getType("[B"));
                    case T_SHORT:
                        return newValue(Type.getType("[S"));
                    case T_INT:
                        return newValue(Type.getType("[I"));
                    case T_FLOAT:
                        return newValue(Type.getType("[F"));
                    case T_DOUBLE:
                        return newValue(Type.getType("[D"));
                    case T_LONG:
                        return newValue(Type.getType("[J"));
                    default:
                        throw new AnalyzerException(insn, "Invalid array type");
                }
            case ANEWARRAY:
                return newValue(Type.getType("[" + Type.getObjectType(((TypeInsnNode) insn).desc)));
            case ARRAYLENGTH:
                return new JumpValue(Type.INT_TYPE);
            case ATHROW:
                return null;
            case CHECKCAST:
                return newValue(Type.getObjectType(((TypeInsnNode) insn).desc));
            case INSTANCEOF:
                return new JumpValue(Type.INT_TYPE);
            case MONITORENTER:
            case MONITOREXIT:
            case IFNULL:
            case IFNONNULL:
                return null;
            default:
                throw new Error("Internal error.");
        }
    }

    @Override
    public JumpValue binaryOperation(final AbstractInsnNode insn, final JumpValue value1, final JumpValue value2) {
        switch (insn.getOpcode()) {
            case IALOAD:
            case BALOAD:
            case CALOAD:
            case SALOAD:
            case IADD:
            case ISUB:
            case IMUL:
            case IDIV:
            case IREM:
            case ISHL:
            case ISHR:
            case IUSHR:
            case IAND:
            case IOR:
            case IXOR:
                return new JumpValue(Type.INT_TYPE);
            case FALOAD:
            case FADD:
            case FSUB:
            case FMUL:
            case FDIV:
            case FREM:
                return new JumpValue(Type.FLOAT_TYPE);
            case LALOAD:
            case LADD:
            case LSUB:
            case LMUL:
            case LDIV:
            case LREM:
            case LSHL:
            case LSHR:
            case LUSHR:
            case LAND:
            case LOR:
            case LXOR:
                return new JumpValue(Type.LONG_TYPE);
            case DALOAD:
            case DADD:
            case DSUB:
            case DMUL:
            case DDIV:
            case DREM:
                return new JumpValue(Type.DOUBLE_TYPE);
            case AALOAD:
                throw new UnsupportedOperationException("TODO arrays");
            case LCMP:
            case FCMPL:
            case FCMPG:
            case DCMPL:
            case DCMPG:
                return new JumpValue(Type.INT_TYPE);
            case IF_ICMPEQ:
            case IF_ICMPNE:
            case IF_ICMPLT:
            case IF_ICMPGE:
            case IF_ICMPGT:
            case IF_ICMPLE:
            case IF_ACMPEQ:
            case IF_ACMPNE:
            case PUTFIELD:
                return null;
            default:
                throw new Error("Internal error.");
        }
    }

    @Override
    public JumpValue ternaryOperation(final AbstractInsnNode insn, final JumpValue value1, final JumpValue value2, final JumpValue value3) {
        return null;
    }

    @Override
    public JumpValue naryOperation(final AbstractInsnNode insn, final List<? extends JumpValue> values) throws AnalyzerException {
        switch (insn.getOpcode()) {
            case INVOKEVIRTUAL:
            case INVOKESPECIAL:
            case INVOKEINTERFACE:
            case INVOKESTATIC: {
                MethodInsnNode method = (MethodInsnNode) insn;
                Type[] args = Type.getArgumentTypes(method.desc);
                int offset = insn.getOpcode() == INVOKESTATIC ? 0 : 1;

                if (values.size() != args.length + offset) {
                    throw new AnalyzerException(insn, "Invalid argument count");
                }

                if (offset == 1) {
                    Type other = Type.getObjectType(method.owner);
                    values.get(0).usedAs(other);
                }

                for (int i = 0; i < args.length; i++) {
                    values.get(i + offset).usedAs(args[i]);
                }

                return newValue(Type.getReturnType(method.desc));
            }
            case INVOKEDYNAMIC: {
                InvokeDynamicInsnNode dynamic = (InvokeDynamicInsnNode) insn;
                Type[] args = Type.getArgumentTypes(dynamic.desc);

                if (values.size() != args.length) {
                    throw new AnalyzerException(insn, "Invalid argument count");
                }

                for (int i = 0; i < args.length; i++) {
                    values.get(i).usedAs(args[i]);
                }

                return newValue(Type.getReturnType(dynamic.desc));
            }
            case MULTIANEWARRAY: {
                return newValue(Type.getType(((MultiANewArrayInsnNode) insn).desc));
            }
            default:
                throw new Error("Internal error.");
        }
    }

    @Override
    public void returnOperation(final AbstractInsnNode insn, final JumpValue value, final JumpValue expected) {
    }

    @Override
    public JumpValue merge(final JumpValue v, final JumpValue w) {
        //v.merge(w.type);
        return v;
    }
}
