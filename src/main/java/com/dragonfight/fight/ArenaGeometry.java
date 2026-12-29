package com.dragonfight.fight;

import com.dragonfight.DragonfightMod;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.dimension.end.EndDragonFight;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.EndPodiumFeature;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.fml.ModList;

import java.util.ArrayList;
import java.util.List;

/**
 * World-based End arena queries. Vanilla assumptions stay as fallbacks.
 * YUNG's Better End Island is detected by mod id only; no YUNG classes are referenced.
 */
public final class ArenaGeometry
{
    public static final String YUNG_MOD_ID = "betterendisland";

    private static final int PORTAL_SCAN_RADIUS = 12;
    private static final int PORTAL_SCAN_MIN_Y   = 16;
    private static final int PORTAL_SCAN_MAX_Y   = 128;
    private static final int CRYSTAL_SCAN_RADIUS = 96;
    private static final int CRYSTAL_SCAN_MIN_Y  = 0;
    private static final int CRYSTAL_SCAN_MAX_Y  = 192;

    private static Boolean yungLoaded;
    private static BlockPos cachedPortal;
    private static BlockPos cachedPerch;
    private static BlockPos cachedOrigin = BlockPos.ZERO;
    private static long     cacheGameTime = Long.MIN_VALUE;
    private static int      cachedSurfaceY = 64;

    private ArenaGeometry()
    {
    }

    public static boolean isYungsBetterEndIslandLoaded()
    {
        if (yungLoaded == null)
        {
            try
            {
                yungLoaded = ModList.get() != null && ModList.get().isLoaded(YUNG_MOD_ID);
            }
            catch (Throwable t)
            {
                DragonfightMod.LOGGER.warn("Could not detect YUNG's Better End Island; using vanilla arena assumptions", t);
                yungLoaded = false;
            }
        }
        return yungLoaded;
    }

    public static boolean useAdjustedArena()
    {
        try
        {
            return DragonfightMod.config.getCommonConfig().yungIslandCompat && isYungsBetterEndIslandLoaded();
        }
        catch (Throwable t)
        {
            return isYungsBetterEndIslandLoaded();
        }
    }

    public static void invalidate()
    {
        cachedPortal = null;
        cachedPerch = null;
        cacheGameTime = Long.MIN_VALUE;
    }

    public static BlockPos fightOrigin(final ServerLevel level, final EnderDragon dragon)
    {
        if (dragon != null)
        {
            return dragon.getFightOrigin();
        }
        return BlockPos.ZERO;
    }

    public static void refresh(final ServerLevel level, final EnderDragon dragon)
    {
        if (level == null)
        {
            return;
        }

        final long time = level.getGameTime();
        if (cachedPortal != null && cachedPerch != null && time - cacheGameTime < 40)
        {
            return;
        }

        cachedOrigin = fightOrigin(level, dragon);
        cachedPortal = findPortal(level, cachedOrigin);
        cachedPerch = findPerch(level, cachedOrigin, cachedPortal);
        cachedSurfaceY = estimateIslandSurface(level, cachedOrigin, cachedPortal);
        cacheGameTime = time;
    }

    public static BlockPos portalPos(final ServerLevel level, final EnderDragon dragon)
    {
        refresh(level, dragon);
        return cachedPortal != null ? cachedPortal : vanillaPortalFallback(cachedOrigin);
    }

    public static BlockPos perchPos(final ServerLevel level, final EnderDragon dragon)
    {
        refresh(level, dragon);
        return cachedPerch != null ? cachedPerch : level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, EndPodiumFeature.getLocation(cachedOrigin));
    }

    public static BlockPos podiumSpawnPos(final ServerLevel level, final EnderDragon dragon)
    {
        final BlockPos perch = perchPos(level, dragon);
        return new BlockPos(perch.getX(), perch.getY(), perch.getZ());
    }

    public static int islandSurfaceY(final ServerLevel level, final EnderDragon dragon)
    {
        refresh(level, dragon);
        return cachedSurfaceY;
    }

    public static boolean isNearPortal(final ServerLevel level, final EnderDragon dragon, final Vec3 pos, final double radius)
    {
        final BlockPos portal = portalPos(level, dragon);
        final double dx = pos.x - (portal.getX() + 0.5D);
        final double dz = pos.z - (portal.getZ() + 0.5D);
        final double dy = pos.y - portal.getY();
        return dx * dx + dz * dz <= radius * radius && Math.abs(dy) <= 16.0D;
    }

    public static boolean isSummoningCrystal(final ServerLevel level, final EnderDragon dragon, final EndCrystal crystal)
    {
        if (crystal == null)
        {
            return false;
        }
        if (crystal.isInvulnerable())
        {
            return true;
        }
        return isNearPortal(level, dragon, crystal.position(), useAdjustedArena() ? 12.0D : 8.0D);
    }

    public static List<EndCrystal> crystalsInArena(final ServerLevel level, final EnderDragon dragon)
    {
        final BlockPos origin = fightOrigin(level, dragon);
        final AABB box = new AABB(
            origin.getX() - CRYSTAL_SCAN_RADIUS,
            CRYSTAL_SCAN_MIN_Y,
            origin.getZ() - CRYSTAL_SCAN_RADIUS,
            origin.getX() + CRYSTAL_SCAN_RADIUS,
            CRYSTAL_SCAN_MAX_Y,
            origin.getZ() + CRYSTAL_SCAN_RADIUS);
        return level.getEntitiesOfClass(EndCrystal.class, box);
    }

    public static List<BlockPos> snapshotFightCrystalHomes(final ServerLevel level, final EnderDragon dragon)
    {
        final List<BlockPos> homes = new ArrayList<>();
        for (final EndCrystal crystal : crystalsInArena(level, dragon))
        {
            if (isSummoningCrystal(level, dragon, crystal))
            {
                continue;
            }
            if (CrystalLevelData.getForLevel(level).isIgnored(crystal.getUUID()))
            {
                continue;
            }
            homes.add(crystal.blockPosition());
        }
        return homes;
    }

    public static int neighborhoodMaxHeight(final ServerLevel level, final int x, final int z, final int radius)
    {
        int max = level.getMinBuildHeight();
        final int step = Math.max(1, radius / 2);
        for (int dx = -radius; dx <= radius; dx += step)
        {
            for (int dz = -radius; dz <= radius; dz += step)
            {
                max = Math.max(max, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x + dx, z + dz));
            }
        }
        max = Math.max(max, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z));
        return max;
    }

    public static boolean isInsideSolid(final ServerLevel level, final int x, final int y, final int z)
    {
        final BlockPos pos = new BlockPos(x, y, z);
        return !level.getBlockState(pos).isAir() && level.getBlockState(pos).blocksMotion();
    }

    public static int surfaceY(final ServerLevel level, final int x, final int z)
    {
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
    }

    private static BlockPos vanillaPortalFallback(final BlockPos origin)
    {
        return new BlockPos(origin.getX(), 64, origin.getZ());
    }

    private static BlockPos findPortal(final ServerLevel level, final BlockPos origin)
    {
        final EndDragonFight fight = level.getDragonFight();
        if (fight != null && fight.portalLocation != null)
        {
            return fight.portalLocation;
        }

        BlockPos found = null;
        int foundDist = Integer.MAX_VALUE;
        final BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int x = origin.getX() - PORTAL_SCAN_RADIUS; x <= origin.getX() + PORTAL_SCAN_RADIUS; x++)
        {
            for (int z = origin.getZ() - PORTAL_SCAN_RADIUS; z <= origin.getZ() + PORTAL_SCAN_RADIUS; z++)
            {
                for (int y = PORTAL_SCAN_MIN_Y; y <= PORTAL_SCAN_MAX_Y; y++)
                {
                    cursor.set(x, y, z);
                    if (level.getBlockState(cursor).is(Blocks.END_PORTAL))
                    {
                        final int dist = Mth.abs(x - origin.getX()) + Mth.abs(z - origin.getZ());
                        if (dist < foundDist)
                        {
                            foundDist = dist;
                            found = cursor.immutable();
                        }
                    }
                }
            }
        }

        if (found != null)
        {
            return found;
        }

        return level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, origin).below();
    }

    private static BlockPos findPerch(final ServerLevel level, final BlockPos origin, final BlockPos portal)
    {
        final BlockPos podium = EndPodiumFeature.getLocation(origin);
        final BlockPos heightmap = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, podium);
        if (!useAdjustedArena())
        {
            return heightmap;
        }

        // YUNG's central tower makes the heightmap at 0,0 the tower roof, which is the real perch.
        // If the roof is missing, sit just above the portal instead of a hard-coded vanilla Y.
        if (heightmap.getY() > portal.getY() + 2)
        {
            return heightmap;
        }
        return portal.above(4);
    }

    private static int estimateIslandSurface(final ServerLevel level, final BlockPos origin, final BlockPos portal)
    {
        int sum = 0;
        int count = 0;
        for (int i = 0; i < 8; i++)
        {
            final double angle = (Math.PI * 2.0D * i) / 8.0D;
            final int x = origin.getX() + Mth.floor(24.0D * Math.cos(angle));
            final int z = origin.getZ() + Mth.floor(24.0D * Math.sin(angle));
            sum += surfaceY(level, x, z);
            count++;
        }
        if (count == 0)
        {
            return portal.getY();
        }
        return Math.max(portal.getY(), sum / count);
    }
}
