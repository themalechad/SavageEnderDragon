package com.dragonfight.config;

import com.cupboard.config.ICommonConfig;
import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.List;

public class CommonConfiguration implements ICommonConfig
{
    public int          dragonDifficulty           = 2;
    public boolean      printDragonPhases          = false;
    public boolean      disableDragonAreaSpawns    = true;
    public List<String> spawnoncrystaldestroy      = Lists.newArrayList("minecraft:phantom");
    public List<String> spawnoncrystalrespawn      = Lists.newArrayList("minecraft:blaze");
    public List<String> spawnwhilelanded           = Lists.newArrayList("minecraft:enderman");
    public double       crystalRespawnTimeModifier = 1.0;
    public boolean doEndCrystalRespawn    = true;
    public double  crystalMeleeKillDamage = 10.0;
    public boolean crystalPotionOnDeath   = true;
    public double       lightningExplosionDensity  = 1.0;
    public boolean      disableLightning           = false;
    public boolean explosionImmunity = true;
    public boolean      antiflightAbility          = true;
    public double       dragonHealthModifier       = 1.0;
    public double dragonHealModifier = 1.0;
    public double       dragonDamageModifier       = 1.0;
    public double       mobSpawnAmountModifier     = 1.0;
    public double       dragonXPModifier           = 1.0;
    public double lightningSoundVolumeModifier = 0.6;
    public boolean yungIslandCompat            = true;
    public int     pathingClearance            = 10;
    public int     maxLightningPerWave         = 12;
    public int     maxExplosionsPerWave        = 10;
    public int     maxMeleeAdds                = 8;
    public int     maxCrystalDeathMobs         = 6;
    public int     maxCrystalRespawnMobs       = 4;
    public boolean disableExplosions           = false;
    public boolean disableLandingFireballs     = false;
    public boolean disableRespawnWarningLightning = false;
    public int     fightWorkInterval           = 1;

    public CommonConfiguration()
    {
    }

    public JsonObject serialize()
    {
        final JsonObject root = new JsonObject();

        final JsonObject entry = new JsonObject();
        entry.addProperty("desc:", "Sets the dragon difficulty modifier, the higher the more difficult the dragon gets."
                                     + "Scales up mob spawn amount, dragon damage and health aswell as crystal respawn intervals. Note that the difficulty already scales on the playercount involved in the fight, this is a static bonus ontop."
                                     + "default:2, vanilla:0");
        entry.addProperty("dragonDifficulty", dragonDifficulty);
        root.add("dragonDifficulty", entry);

        final JsonObject entry8 = new JsonObject();
        entry8.addProperty("desc:", "Modifies crystal respawn time, 0.5 = spawns twice as fast, 2 = twice as slow. default:1.0");
        entry8.addProperty("crystalRespawnTimeModifier", crystalRespawnTimeModifier);
        root.add("crystalRespawnTimeModifier", entry8);

        final JsonObject entry12 = new JsonObject();
        entry12.addProperty("desc:", "Set whether end crystals respawn at all. default:true");
        entry12.addProperty("doEndCrystalRespawn", doEndCrystalRespawn);
        root.add("doEndCrystalRespawn", entry12);

        final JsonObject entry14 = new JsonObject();
        entry14.addProperty("desc:",
            "Set the current health percent the dragon looses when an end crystal is killed by a player in close quarters. default:10, 0 to disable, 100 to instant kill the dragon");
        entry14.addProperty("crystalMeleeKillDamage", crystalMeleeKillDamage);
        root.add("crystalMeleeKillDamage", entry14);

        final JsonObject entry11 = new JsonObject();
        entry11.addProperty("desc:",
            "Enables end crystals to spawn a lingering harmful potion effect around them on death. Duration scales with difficulty and crystal respawn modifier. default:true");
        entry11.addProperty("crystalPotionOnDeath", crystalPotionOnDeath);
        root.add("crystalPotionOnDeath", entry11);

        final JsonObject entry9 = new JsonObject();
        entry9.addProperty("desc:", "Modifies lightning and explosion density, 0.5 = half as many, 2 = twice as many. default:1.0");
        entry9.addProperty("lightningExplosionDensity", lightningExplosionDensity);
        root.add("lightningExplosionDensity", entry9);

        final JsonObject entry10 = new JsonObject();
        entry10.addProperty("desc:", "Disables lightning spawns: default:false");
        entry10.addProperty("disableLightning", disableLightning);
        root.add("disableLightning", entry10);

        final JsonObject entry15 = new JsonObject();
        entry15.addProperty("desc:", "Enables anti-flight ability: default:true");
        entry15.addProperty("antiflightAbility", antiflightAbility);
        root.add("antiflightAbility", entry15);

        final JsonObject entry22 = new JsonObject();
        entry22.addProperty("desc:", "Enables explosion damage immunity for the dragon, note that beds are always immune regardless of this setting: default:true");
        entry22.addProperty("explosionImmunity", explosionImmunity);
        root.add("explosionImmunity", entry22);

        final JsonObject entry16 = new JsonObject();
        entry16.addProperty("desc:", "Sets the dragon health modifier: default:1.0");
        entry16.addProperty("dragonHealthModifier", dragonHealthModifier);
        root.add("dragonHealthModifier", entry16);

        final JsonObject entry17 = new JsonObject();
        entry17.addProperty("desc:", "Sets the dragon damage modifier: default:1.0");
        entry17.addProperty("dragonDamageModifier", dragonDamageModifier);
        root.add("dragonDamageModifier", entry17);

        final JsonObject entry18 = new JsonObject();
        entry18.addProperty("desc:", "Sets the mob spawn amount modifier: default:1.0");
        entry18.addProperty("mobSpawnAmountModifier", mobSpawnAmountModifier);
        root.add("mobSpawnAmountModifier", entry18);

        final JsonObject entry20 = new JsonObject();
        entry20.addProperty("desc:", "Sets the XP drop modifier: default:1.0");
        entry20.addProperty("dragonXPModifier", dragonXPModifier);
        root.add("dragonXPModifier", entry20);

        final JsonObject entry23 = new JsonObject();
        entry23.addProperty("desc:", "Sets the modifier on the dragon's healing received from existing end crystals: default:1.0");
        entry23.addProperty("dragonHealModifier", dragonHealModifier);
        root.add("dragonHealModifier", entry23);

        final JsonObject entry21 = new JsonObject();
        entry21.addProperty("desc:", "Sets the lightning sound modifier as vanilla's sound is very loud, only works on clientside: default:0.6");
        entry21.addProperty("lightningSoundVolumeModifier", lightningSoundVolumeModifier);
        root.add("lightningSoundVolumeModifier", entry21);

        final JsonObject entry2 = new JsonObject();
        entry2.addProperty("desc:", "Prints the dragon phase in chat if enabled: default:false");
        entry2.addProperty("printDragonPhases", printDragonPhases);
        root.add("printDragonPhases", entry2);

        final JsonObject entry3 = new JsonObject();
        entry3.addProperty("desc:", "Disables mob spawning on the Dragon island during the fight: default:true");
        entry3.addProperty("disableDragonAreaSpawns", disableDragonAreaSpawns);
        root.add("disableDragonAreaSpawns", entry3);

        root.addProperty("descSpawnEntries",
          "Below are configuration options for entity spawning, when trying to use nbt append it right after the entity type, e.g. minecraft:zombie{}. Put a backslash in front of all quotation marks");

        final JsonObject entry4 = new JsonObject();
        entry4.addProperty("desc:",
          "List of mobs spawning when a crystal is destroyed at range, intended to be flying or ranged to close the gap: e.g. format :  [\"minecraft:zombie\", \"minecraft:creeper\"]");
        final JsonArray list4 = new JsonArray();
        for (final String name : spawnoncrystaldestroy)
        {
            list4.add(name);
        }
        entry4.add("spawnoncrystaldestroy", list4);
        root.add("spawnoncrystaldestroy", entry4);

        final JsonObject entry5 = new JsonObject();
        entry5.addProperty("desc:",
            "List of mobs spawning on crystal respawn, intended to be ranged to ward off players from a distance: e.g. format :  [\"minecraft:blaze\"]");
        final JsonArray list5 = new JsonArray();
        for (final String name : spawnoncrystalrespawn)
        {
            list5.add(name);
        }
        entry5.add("spawnoncrystalrespawn", list5);
        root.add("spawnoncrystalrespawn", entry5);

        final JsonObject entry6 = new JsonObject();
        entry6.addProperty("desc:",
          "List of mobs spawning while the dragon is sitting in the middle, intended to be melee and not vulnerable to ranged: e.g. format :  [\"minecraft:zombie\", \"minecraft:creeper\"]");
        final JsonArray list6 = new JsonArray();
        for (final String name : spawnwhilelanded)
        {
            list6.add(name);
        }
        entry6.add("spawnwhilelanded", list6);
        root.add("spawnwhilelanded", entry6);

        final JsonObject entry24 = new JsonObject();
        entry24.addProperty("desc:",
            "When true and YUNG's Better End Island is installed, read portal, crystal and tower positions from the world and rebuild dragon path nodes around the real terrain. Vanilla behaviour is unchanged when that mod is absent. default:true");
        entry24.addProperty("yungIslandCompat", yungIslandCompat);
        root.add("yungIslandCompat", entry24);

        final JsonObject entry25 = new JsonObject();
        entry25.addProperty("desc:",
            "Blocks of clearance kept above nearby terrain and towers when rebuilding dragon path nodes and fly targets on YUNG's island. default:10, range:4-24");
        entry25.addProperty("pathingClearance", pathingClearance);
        root.add("pathingClearance", entry25);

        final JsonObject entry26 = new JsonObject();
        entry26.addProperty("desc:",
            "Maximum lightning bolts spawned by one circular lightning wave. Lower this to reduce fight lag. default:12, range:0-64, 0 disables wave lightning");
        entry26.addProperty("maxLightningPerWave", maxLightningPerWave);
        root.add("maxLightningPerWave", entry26);

        final JsonObject entry27 = new JsonObject();
        entry27.addProperty("desc:",
            "Maximum explosions spawned by one circular explosion wave. Lower this to reduce fight lag. default:10, range:0-64, 0 disables wave explosions");
        entry27.addProperty("maxExplosionsPerWave", maxExplosionsPerWave);
        root.add("maxExplosionsPerWave", entry27);

        final JsonObject entry28 = new JsonObject();
        entry28.addProperty("desc:",
            "Maximum melee adds alive at once while the dragon is sitting. default:8, range:0-32, 0 disables sitting adds");
        entry28.addProperty("maxMeleeAdds", maxMeleeAdds);
        root.add("maxMeleeAdds", entry28);

        final JsonObject entry29 = new JsonObject();
        entry29.addProperty("desc:",
            "Maximum mobs spawned when a crystal is destroyed at range. default:6, range:0-16, 0 disables those spawns");
        entry29.addProperty("maxCrystalDeathMobs", maxCrystalDeathMobs);
        root.add("maxCrystalDeathMobs", entry29);

        final JsonObject entry30 = new JsonObject();
        entry30.addProperty("desc:",
            "Maximum mobs spawned when a crystal respawns. default:4, range:0-16, 0 disables those spawns");
        entry30.addProperty("maxCrystalRespawnMobs", maxCrystalRespawnMobs);
        root.add("maxCrystalRespawnMobs", entry30);

        final JsonObject entry31 = new JsonObject();
        entry31.addProperty("desc:",
            "Disables the advancing explosion circles used in the late fight. default:false");
        entry31.addProperty("disableExplosions", disableExplosions);
        root.add("disableExplosions", entry31);

        final JsonObject entry32 = new JsonObject();
        entry32.addProperty("desc:",
            "Disables the extra fireballs dropped while the dragon is sitting on the ground. default:false");
        entry32.addProperty("disableLandingFireballs", disableLandingFireballs);
        root.add("disableLandingFireballs", entry32);

        final JsonObject entry33 = new JsonObject();
        entry33.addProperty("desc:",
            "Disables the warning lightning circle that appears shortly before a crystal respawns. default:false");
        entry33.addProperty("disableRespawnWarningLightning", disableRespawnWarningLightning);
        root.add("disableRespawnWarningLightning", entry33);

        final JsonObject entry34 = new JsonObject();
        entry34.addProperty("desc:",
            "How often, in ticks, the custom fight manager runs its heavier per-tick work. 1 keeps the original cadence. Higher values reduce lag. default:1, range:1-10");
        entry34.addProperty("fightWorkInterval", fightWorkInterval);
        root.add("fightWorkInterval", entry34);

        return root;
    }

    public void deserialize(JsonObject data)
    {
        dragonDifficulty = data.get("dragonDifficulty").getAsJsonObject().get("dragonDifficulty").getAsInt();
        crystalRespawnTimeModifier = data.get("crystalRespawnTimeModifier").getAsJsonObject().get("crystalRespawnTimeModifier").getAsDouble();
        lightningExplosionDensity = Math.max(0.01, data.get("lightningExplosionDensity").getAsJsonObject().get("lightningExplosionDensity").getAsDouble());
        dragonHealthModifier = data.get("dragonHealthModifier").getAsJsonObject().get("dragonHealthModifier").getAsDouble();
        dragonDamageModifier = data.get("dragonDamageModifier").getAsJsonObject().get("dragonDamageModifier").getAsDouble();
        dragonXPModifier = data.get("dragonXPModifier").getAsJsonObject().get("dragonXPModifier").getAsDouble();
        mobSpawnAmountModifier = data.get("mobSpawnAmountModifier").getAsJsonObject().get("mobSpawnAmountModifier").getAsDouble();
        printDragonPhases = data.get("printDragonPhases").getAsJsonObject().get("printDragonPhases").getAsBoolean();
        antiflightAbility = data.get("antiflightAbility").getAsJsonObject().get("antiflightAbility").getAsBoolean();
        explosionImmunity = data.get("explosionImmunity").getAsJsonObject().get("explosionImmunity").getAsBoolean();
        disableLightning = data.get("disableLightning").getAsJsonObject().get("disableLightning").getAsBoolean();
        disableDragonAreaSpawns = data.get("disableDragonAreaSpawns").getAsJsonObject().get("disableDragonAreaSpawns").getAsBoolean();
        spawnoncrystaldestroy = new ArrayList<>();
        for (final JsonElement element : data.get("spawnoncrystaldestroy").getAsJsonObject().get("spawnoncrystaldestroy").getAsJsonArray())
        {
            spawnoncrystaldestroy.add(element.getAsString());
        }

        spawnoncrystalrespawn = new ArrayList<>();
        for (final JsonElement element : data.get("spawnoncrystalrespawn").getAsJsonObject().get("spawnoncrystalrespawn").getAsJsonArray())
        {
            spawnoncrystalrespawn.add(element.getAsString());
        }
        spawnwhilelanded = new ArrayList<>();
        for (final JsonElement element : data.get("spawnwhilelanded").getAsJsonObject().get("spawnwhilelanded").getAsJsonArray())
        {
            spawnwhilelanded.add(element.getAsString());
        }

        lightningSoundVolumeModifier = data.get("lightningSoundVolumeModifier").getAsJsonObject().get("lightningSoundVolumeModifier").getAsDouble();
        doEndCrystalRespawn = data.get("doEndCrystalRespawn").getAsJsonObject().get("doEndCrystalRespawn").getAsBoolean();
        crystalMeleeKillDamage = data.get("crystalMeleeKillDamage").getAsJsonObject().get("crystalMeleeKillDamage").getAsDouble();
        crystalPotionOnDeath = data.get("crystalPotionOnDeath").getAsJsonObject().get("crystalPotionOnDeath").getAsBoolean();
        dragonHealModifier = data.get("dragonHealModifier").getAsJsonObject().get("dragonHealModifier").getAsDouble();

        yungIslandCompat = readBoolean(data, "yungIslandCompat", yungIslandCompat);
        pathingClearance = clamp(readInt(data, "pathingClearance", pathingClearance), 4, 24);
        maxLightningPerWave = clamp(readInt(data, "maxLightningPerWave", maxLightningPerWave), 0, 64);
        maxExplosionsPerWave = clamp(readInt(data, "maxExplosionsPerWave", maxExplosionsPerWave), 0, 64);
        maxMeleeAdds = clamp(readInt(data, "maxMeleeAdds", maxMeleeAdds), 0, 32);
        maxCrystalDeathMobs = clamp(readInt(data, "maxCrystalDeathMobs", maxCrystalDeathMobs), 0, 16);
        maxCrystalRespawnMobs = clamp(readInt(data, "maxCrystalRespawnMobs", maxCrystalRespawnMobs), 0, 16);
        disableExplosions = readBoolean(data, "disableExplosions", disableExplosions);
        disableLandingFireballs = readBoolean(data, "disableLandingFireballs", disableLandingFireballs);
        disableRespawnWarningLightning = readBoolean(data, "disableRespawnWarningLightning", disableRespawnWarningLightning);
        fightWorkInterval = clamp(readInt(data, "fightWorkInterval", fightWorkInterval), 1, 10);
        ConfigurationCache.onConfigChanged();
    }

    private static boolean readBoolean(final JsonObject data, final String key, final boolean fallback)
    {
        if (!data.has(key) || !data.get(key).isJsonObject() || !data.get(key).getAsJsonObject().has(key))
        {
            return fallback;
        }
        return data.get(key).getAsJsonObject().get(key).getAsBoolean();
    }

    private static int readInt(final JsonObject data, final String key, final int fallback)
    {
        if (!data.has(key) || !data.get(key).isJsonObject() || !data.get(key).getAsJsonObject().has(key))
        {
            return fallback;
        }
        return data.get(key).getAsJsonObject().get(key).getAsInt();
    }

    private static int clamp(final int value, final int min, final int max)
    {
        return Math.max(min, Math.min(max, value));
    }
}
