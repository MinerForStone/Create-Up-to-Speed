package com.sparkilab.up_to_speed.mixin;

import com.simibubi.create.content.kinetics.transmission.sequencer.Instruction;
import com.simibubi.create.content.kinetics.transmission.sequencer.SequencedGearshiftBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SequencedGearshiftBlockEntity.class)
public abstract class SequencedGearshiftBlockEntityMixin extends KineticBlockEntityMixin {

    @Shadow
    int currentInstruction;

    @Shadow
    int currentInstructionDuration;

    @Shadow
    float currentInstructionProgress;

    @Shadow
    public abstract Instruction getInstruction(int instructionIndex);

    /**
     * This solution kinda sucks ass, but it works, which is better than every other thing I've tried
     */
    @Override
    public void createUpToSpeed$getSpeed(CallbackInfoReturnable<Float> cir) {
        BlockEntity beThis = (BlockEntity) (Object) this;
        if (beThis.getLevel() != null && beThis.getLevel().tickRateManager().isFrozen()) {
            cir.setReturnValue(0.0f);
            return;
        }
        cir.setReturnValue(getTheoreticalSpeed());
    }

    @Inject(method = "onSpeedChanged", at = @At("TAIL"))
    public void createUpToSpeed$onSpeedChanged(float previousSpeed, CallbackInfo ci) {
        Instruction instruction = getInstruction(currentInstruction);
        currentInstructionDuration = ((InstructionInvoker) instruction).callGetDuration(currentInstructionProgress, getSpeed() * Math.min(1, capacity/stress));
    }
}
