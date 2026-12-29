package com.llamalad7.mixinextras.sugar.impl;

import org.objectweb.asm.Type;
import org.objectweb.asm.tree.analysis.Value;
import org.spongepowered.asm.mixin.transformer.ClassInfo;

import java.util.Objects;

public class JumpValue implements Value {
    public Type type;

    public JumpValue(Type type) {
        this.type = type;
    }

    public void atMost(Type other) {
        type = ClassInfo.getCommonSuperClassOrInterface(type, other).getType();
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        JumpValue jumpValue = (JumpValue) o;
        return Objects.equals(type, jumpValue.type);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(type);
    }

    @Override
    public String toString() {
        return Objects.toString(type);
    }

    @Override
    public int getSize() {
        return type.getSize();
    }
}
