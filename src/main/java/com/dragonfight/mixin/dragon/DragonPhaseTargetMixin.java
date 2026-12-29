package com.dragonfight.mixin.dragon;

import com.dragonfight.fight.DragonPathing;
import net.minecraft.world.entity.boss.enderdragon.phases.AbstractDragonPhaseInstance;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonChargePlayerPhase;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonDeathPhase;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonHoldingPatternPhase;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonLandingApproachPhase;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonLandingPhase;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonStrafePlayerPhase;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonTakeoffPhase;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({
    DragonHoldingPatternPhase.class,
    DragonStrafePlayerPhase.class,
    DragonLandingApproachPhase.class,
    DragonLandingPhase.class,
    DragonTakeoffPhase.class,
    DragonChargePlayerPhase.class,
    DragonDeathPhase.class
})
public abstract class DragonPhaseTargetMixin
{
    @Inject(method = "getFlyTargetLocation", at = @At("RETURN"), cancellable = true)
    private void dragonfight$adjustFlyTarget(final CallbackInfoReturnable<Vec3> cir)
    {
        final AbstractDragonPhaseInstance phase = (AbstractDragonPhaseInstance) (Object) this;
        final Vec3 original = cir.getReturnValue();
        final Vec3 adjusted = DragonPathing.adjustFlyTarget(phase.dragon, original);
        if (adjusted != original)
        {
            cir.setReturnValue(adjusted);
        }
    }
}
