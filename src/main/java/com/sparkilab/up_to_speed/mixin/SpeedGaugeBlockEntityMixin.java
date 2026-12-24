package com.sparkilab.up_to_speed.mixin;

import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.gauge.SpeedGaugeBlockEntity;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(SpeedGaugeBlockEntity.class)
public abstract class SpeedGaugeBlockEntityMixin {

    @Inject(method = "addToGoggleTooltip", at = @At("RETURN"))
    public void addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking, CallbackInfoReturnable<Boolean> cir) {
        KineticBlockEntity kbeThis = (KineticBlockEntity) (Object) this;
        if (kbeThis.isOverStressed()) {
            IRotate.SpeedLevel.getFormattedSpeedText(kbeThis.getSpeed(), false)
                    .forGoggles(tooltip);
        }
    }
}
