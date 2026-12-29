package com.dragonfight.mixin.dragon;

import com.dragonfight.fight.DragonPathing;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnderDragon.class)
public abstract class EnderDragonPathingMixin
{
    @Shadow
    private Node[] nodes;

    private boolean dragonfight$adjusting;

    @Inject(method = "findClosestNode()I", at = @At("RETURN"))
    private void dragonfight$rebuildNodes(final CallbackInfoReturnable<Integer> cir)
    {
        if (dragonfight$adjusting)
        {
            return;
        }
        dragonfight$adjusting = true;
        try
        {
            DragonPathing.adjustNodesIfNeeded((EnderDragon) (Object) this, this.nodes);
        }
        finally
        {
            dragonfight$adjusting = false;
        }
    }

    @Inject(method = "findClosestNode(DDD)I", at = @At("HEAD"))
    private void dragonfight$rebuildNodesForPoint(final double x, final double y, final double z, final CallbackInfoReturnable<Integer> cir)
    {
        final EnderDragon dragon = (EnderDragon) (Object) this;
        if (this.nodes[0] == null)
        {
            dragon.findClosestNode();
        }
        DragonPathing.adjustNodesIfNeeded(dragon, this.nodes);
    }
}
