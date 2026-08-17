package com.BreadRes.DesertStorms.logic;

import com.BreadRes.DesertStorms.DesertStorms;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;

public final class StormBiomeTags {

    public static final TagKey<Biome> STORM_BIOMES =
            TagKey.create(
                    Registries.BIOME,
                    ResourceLocation.fromNamespaceAndPath(
                            DesertStorms.MODID,
                            "storm_biomes"
                    )
            );

    public static final TagKey<Biome> STORM_BIOME_BLACKLIST =
            TagKey.create(
                    Registries.BIOME,
                    ResourceLocation.fromNamespaceAndPath(
                            DesertStorms.MODID,
                            "storm_biome_blacklist"
                    )
            );

    private StormBiomeTags() {
    }
}
