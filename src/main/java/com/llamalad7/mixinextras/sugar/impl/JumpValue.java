package com.llamalad7.mixinextras.sugar.impl;

import org.objectweb.asm.Type;
import org.objectweb.asm.tree.analysis.Value;
import org.spongepowered.asm.mixin.transformer.ClassInfo;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class JumpValue implements Value {
    public final Type initialType;
    public final Set<Type> usedAs = new HashSet<>();

    public JumpValue(Type type) {
        this.initialType = type;
    }

    public void usedAs(Type type) {
        usedAs.add(type);
    }

    public boolean isValid(Type child) {
        ClassInfo childInfo = ClassInfo.forType(child, ClassInfo.TypeLookup.ELEMENT_TYPE);

        if (childInfo == null) {
            return false;
        }

        if (usedAs.isEmpty()) {
            if (initialType == null) {
                return false;
            }

            return childInfo.findSuperClass(initialType.getInternalName(), ClassInfo.Traversal.NONE, true) == null;
        }

        for (Type parent : usedAs) {
            if (childInfo.findSuperClass(parent.getInternalName(), ClassInfo.Traversal.NONE, true) == null) {
                return false;
            }
        }

        return true;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        JumpValue jumpValue = (JumpValue) o;
        return Objects.equals(initialType, jumpValue.initialType) && Objects.equals(usedAs, jumpValue.usedAs);
    }

    @Override
    public int hashCode() {
        return Objects.hash(initialType, usedAs);
    }

    @Override
    public String toString() {
        return Objects.toString(initialType) + usedAs;
    }

    @Override
    public int getSize() {
        return initialType == Type.LONG_TYPE || initialType == Type.DOUBLE_TYPE ? 2 : 1;
    }
}
