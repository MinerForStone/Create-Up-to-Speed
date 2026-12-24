package com.sparkilab.up_to_speed.mixin;

import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.SyncedBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(KineticBlockEntity.class)
public abstract class KineticBlockEntityMixin {

    @Shadow
    public boolean networkDirty;

    @Shadow
    protected float capacity;

    @Shadow
    protected float stress;

    @Shadow
    private int networkSize;

    @Shadow
    protected boolean overStressed;

    @Shadow
    public abstract float getSpeed();

    @Shadow
    public abstract void onSpeedChanged(float previousSpeed);

    @Shadow
    public abstract float getTheoreticalSpeed();

    @Shadow
    protected float speed;

    /**
     * @author Sparki
     * @reason Updates to speed now occur more often than just overstress events, so we need to reflect that here.
     */
    @Overwrite
    public void updateFromNetwork(float maxStress, float currentStress, int networkSize) {
        SyncedBlockEntity sbeThis = ((SyncedBlockEntity) (Object) this);

        networkDirty = false;
        this.networkSize = networkSize;
        boolean overStressed = maxStress < currentStress && IRotate.StressImpact.isEnabled();
        sbeThis.setChanged();

        if (overStressed != this.overStressed || maxStress != this.capacity || currentStress != this.stress) {
            this.overStressed = overStressed;
            this.capacity = maxStress;
            this.stress = currentStress;
            onSpeedChanged(0); // Hacky but it seems to work
            sbeThis.sendData();
        }
    }

    @Inject(method = "getSpeed", at = @At("RETURN"), cancellable = true)
    public void createUpToSpeed$getSpeed(CallbackInfoReturnable<Float> cir) {
        BlockEntity beThis = (BlockEntity) (Object) this;
        if (capacity == 0 || beThis.getLevel() != null && beThis.getLevel().tickRateManager().isFrozen()) {
            cir.setReturnValue(0.0f);
            return;
        }
        cir.setReturnValue(getTheoreticalSpeed() * Math.min(1, capacity/stress));
    }
}
