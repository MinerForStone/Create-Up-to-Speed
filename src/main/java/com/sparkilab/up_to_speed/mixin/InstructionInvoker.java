package com.sparkilab.up_to_speed.mixin;

import com.simibubi.create.content.kinetics.transmission.sequencer.Instruction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Instruction.class)
public interface InstructionInvoker {
    @Invoker
    int callGetDuration(float currentProgress, float speed);
}
