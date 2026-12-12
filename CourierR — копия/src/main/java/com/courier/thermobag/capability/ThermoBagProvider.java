package com.courier.thermobag.capability;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ThermoBagProvider implements ICapabilityProvider, INBTSerializable<CompoundTag> {
    public static final Capability<ThermoBagCapability> CAPABILITY =
            CapabilityManager.get(new CapabilityToken<>() {
            });

    private final ThermoBagCapability capability = new ThermoBagCapability();
    private final LazyOptional<ThermoBagCapability> lazy = LazyOptional.of(() -> this.capability);

    @NotNull
    @Override
    public <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        return cap == CAPABILITY ? this.lazy.cast() : LazyOptional.empty();
    }

    public ThermoBagCapability get() {
        return this.capability;
    }

    @Override
    public CompoundTag serializeNBT() {
        return this.capability.serializeNBT();
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        this.capability.deserializeNBT(nbt);
    }
}
