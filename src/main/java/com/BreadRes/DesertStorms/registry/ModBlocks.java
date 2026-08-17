package com.BreadRes.DesertStorms.registry;

import com.BreadRes.DesertStorms.DesertStorms;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class ModBlocks {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(
                    Registries.BLOCK,
                    DesertStorms.MODID
            );

    public static final Supplier<Block> SAND_DRIFT =
            BLOCKS.register(
                    "sand_drift",
                    () ->
                            new CarpetBlock(
                                    BlockBehaviour.Properties
                                            .of()
                                            .mapColor(MapColor.SAND)
                                            .strength(0.08f)
                                            .sound(SoundType.SAND)
                                            .noOcclusion()
                                            .pushReaction(
                                                    PushReaction.DESTROY
                                            )
                            )
            );

    private ModBlocks() {
    }
}
