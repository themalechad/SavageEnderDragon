package com.dragonfight.fight;

import com.dragonfight.DragonfightMod;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonDeathPhase;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonLandingPhase;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonPhaseInstance;
import net.minecraft.world.entity.boss.enderdragon.phases.DragonTakeoffPhase;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.phys.Vec3;

/**
 * Rebuilds the vanilla 24-node dragon path graph from the real island, towers and perch.
 * Vanilla node topology is preserved so adjacency stays valid. Work is bounded and cached.
 */
public final class DragonPathing
{
    private static final int NODE_COUNT = 24;

    private static int lastAdjustTick = Integer.MIN_VALUE;
    private static int lastDragonId   = Integer.MIN_VALUE;

    private DragonPathing()
    {
    }

    public static void adjustNodesIfNeeded(final EnderDragon dragon, final Node[] nodes)
    {
        if (dragon == null || nodes == null || dragon.level().isClientSide || !(dragon.level() instanceof ServerLevel level))
        {
            return;
        }
        if (!ArenaGeometry.useAdjustedArena())
        {
            return;
        }
        if (nodes[0] == null)
        {
            return;
        }

        try
        {
            final int tick = dragon.tickCount;
            if (dragon.getId() == lastDragonId && tick - lastAdjustTick < 40)
            {
                return;
            }

            ArenaGeometry.refresh(level, dragon);
            rebuildNodes(level, dragon, nodes);
            lastAdjustTick = tick;
            lastDragonId = dragon.getId();
        }
        catch (Throwable t)
        {
            DragonfightMod.LOGGER.warn("Dragon path node rebuild failed; leaving vanilla nodes in place", t);
        }
    }

    public static Vec3 adjustFlyTarget(final EnderDragon dragon, final Vec3 target)
    {
        if (target == null || dragon == null || dragon.level().isClientSide || !(dragon.level() instanceof ServerLevel level))
        {
            return target;
        }
        if (!ArenaGeometry.useAdjustedArena())
        {
            return target;
        }

        try
        {
            ArenaGeometry.refresh(level, dragon);
            final DragonPhaseInstance phase = dragon.getPhaseManager().getCurrentPhase();
            if (phase instanceof DragonLandingPhase || phase instanceof DragonDeathPhase || phase instanceof DragonTakeoffPhase)
            {
                final BlockPos perch = ArenaGeometry.perchPos(level, dragon);
                return Vec3.atBottomCenterOf(perch);
            }

            final int clearance = DragonfightMod.config.getCommonConfig().pathingClearance;
            final int x = Mth.floor(target.x);
            final int z = Mth.floor(target.z);
            final int obstacle = ArenaGeometry.neighborhoodMaxHeight(level, x, z, 4);
            final double minY = obstacle + clearance;
            if (target.y < minY)
            {
                return new Vec3(target.x, minY, target.z);
            }
            return target;
        }
        catch (Throwable t)
        {
            DragonfightMod.LOGGER.warn("Dragon fly target adjust failed; using vanilla target", t);
            return target;
        }
    }

    public static void reset()
    {
        lastAdjustTick = Integer.MIN_VALUE;
        lastDragonId = Integer.MIN_VALUE;
        ArenaGeometry.invalidate();
    }

    private static void rebuildNodes(final ServerLevel level, final EnderDragon dragon, final Node[] nodes)
    {
        final BlockPos origin = dragon.getFightOrigin();
        final int clearance = DragonfightMod.config.getCommonConfig().pathingClearance;
        final int[] radii = ringRadii(level, origin);

        for (int i = 0; i < NODE_COUNT; i++)
        {
            final int radius;
            final int count;
            final int index;
            if (i < 12)
            {
                radius = radii[0];
                count = 12;
                index = i;
            }
            else if (i < 20)
            {
                radius = radii[1];
                count = 8;
                index = i - 12;
            }
            else
            {
                radius = radii[2];
                count = 4;
                index = i - 20;
            }

            final double angle = 2.0D * (-Math.PI + (Math.PI / count) * index);
            int x = origin.getX() + Mth.floor(radius * Math.cos(angle));
            int z = origin.getZ() + Mth.floor(radius * Math.sin(angle));

            final int[] cleared = pushOutOfObstacle(level, origin, x, z, clearance);
            x = cleared[0];
            z = cleared[1];

            final int neighborhood = ArenaGeometry.neighborhoodMaxHeight(level, x, z, 6);
            final int y = Math.max(level.getSeaLevel() + 10, neighborhood + clearance);
            nodes[i] = new Node(x, y, z);
        }
    }

    /**
     * Outer / middle / inner ring radii chosen from the real tower footprint.
     * Vanilla rings stay 60 / 40 / 20 when the arena is vanilla-sized.
     */
    private static int[] ringRadii(final ServerLevel level, final BlockPos origin)
    {
        int outer = 60;
        int middle = 40;
        int inner = 20;

        final int towerRadius = estimateCentralTowerRadius(level, origin);
        if (towerRadius >= 12)
        {
            inner = Math.max(inner, towerRadius + 10);
        }

        final int pillarOuter = estimatePillarOuterRadius(level, origin);
        if (pillarOuter >= 48)
        {
            outer = Math.max(outer, pillarOuter + 10);
            middle = Mth.clamp((inner + pillarOuter) / 2, inner + 6, pillarOuter - 8);
        }

        return new int[] {outer, middle, inner};
    }

    private static int estimateCentralTowerRadius(final ServerLevel level, final BlockPos origin)
    {
        final int perchY = ArenaGeometry.perchPos(level, null).getY();
        final int surface = ArenaGeometry.islandSurfaceY(level, null);
        if (perchY <= surface + 6)
        {
            return 4;
        }

        int radius = 4;
        for (int r = 4; r <= 20; r++)
        {
            boolean hit = false;
            for (int i = 0; i < 8; i++)
            {
                final double angle = (Math.PI * 2.0D * i) / 8.0D;
                final int x = origin.getX() + Mth.floor(r * Math.cos(angle));
                final int z = origin.getZ() + Mth.floor(r * Math.sin(angle));
                if (ArenaGeometry.surfaceY(level, x, z) >= perchY - 2)
                {
                    hit = true;
                    break;
                }
            }
            if (hit)
            {
                radius = r;
            }
            else if (r > 8)
            {
                break;
            }
        }
        return radius;
    }

    private static int estimatePillarOuterRadius(final ServerLevel level, final BlockPos origin)
    {
        final int surface = ArenaGeometry.islandSurfaceY(level, null);
        int outer = 42;
        for (int r = 36; r <= 72; r += 2)
        {
            boolean tall = false;
            for (int i = 0; i < 12; i++)
            {
                final double angle = (Math.PI * 2.0D * i) / 12.0D;
                final int x = origin.getX() + Mth.floor(r * Math.cos(angle));
                final int z = origin.getZ() + Mth.floor(r * Math.sin(angle));
                if (ArenaGeometry.surfaceY(level, x, z) >= surface + 18)
                {
                    tall = true;
                    break;
                }
            }
            if (tall)
            {
                outer = r + 8;
            }
        }
        return outer;
    }

    private static int[] pushOutOfObstacle(final ServerLevel level, final BlockPos origin, final int x, final int z, final int clearance)
    {
        final int surface = ArenaGeometry.surfaceY(level, x, z);
        final int island = ArenaGeometry.islandSurfaceY(level, null);
        if (surface < island + 12)
        {
            return new int[] {x, z};
        }

        final double dx = x - origin.getX();
        final double dz = z - origin.getZ();
        final double len = Math.max(1.0D, Math.sqrt(dx * dx + dz * dz));
        int nx = x;
        int nz = z;
        for (int step = 1; step <= 12; step++)
        {
            nx = origin.getX() + Mth.floor((len + step) * dx / len);
            nz = origin.getZ() + Mth.floor((len + step) * dz / len);
            if (ArenaGeometry.surfaceY(level, nx, nz) < island + 12
                && ArenaGeometry.neighborhoodMaxHeight(level, nx, nz, 3) < island + 12)
            {
                return new int[] {nx, nz};
            }
        }
        return new int[] {x, z};
    }
}
