package com.BreadRes.DesertStorms.mixin.client;

import com.BreadRes.DesertStorms.client.StormCoordinateScrambler;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityHudCoordinateMixin {

    @Inject(
            method = "getX()D",
            at = @At("HEAD"),
            cancellable = true
    )
    private void desertstorms$fakeX(
            CallbackInfoReturnable<Double> cir
    ) {
        if (
                StormCoordinateScrambler.shouldSpoof(
                        (Entity) (Object) this
                )
        ) {
            cir.setReturnValue(
                    StormCoordinateScrambler.getFakeX()
            );
        }
    }

    @Inject(
            method = "getY()D",
            at = @At("HEAD"),
            cancellable = true
    )
    private void desertstorms$fakeY(
            CallbackInfoReturnable<Double> cir
    ) {
        if (
                StormCoordinateScrambler.shouldSpoof(
                        (Entity) (Object) this
                )
        ) {
            cir.setReturnValue(
                    StormCoordinateScrambler.getFakeY()
            );
        }
    }

    @Inject(
            method = "getZ()D",
            at = @At("HEAD"),
            cancellable = true
    )
    private void desertstorms$fakeZ(
            CallbackInfoReturnable<Double> cir
    ) {
        if (
                StormCoordinateScrambler.shouldSpoof(
                        (Entity) (Object) this
                )
        ) {
            cir.setReturnValue(
                    StormCoordinateScrambler.getFakeZ()
            );
        }
    }

    @Inject(
            method = "getBlockX()I",
            at = @At("HEAD"),
            cancellable = true
    )
    private void desertstorms$fakeBlockX(
            CallbackInfoReturnable<Integer> cir
    ) {
        if (
                StormCoordinateScrambler.shouldSpoof(
                        (Entity) (Object) this
                )
        ) {
            cir.setReturnValue(
                    StormCoordinateScrambler.getFakeBlockX()
            );
        }
    }

    @Inject(
            method = "getBlockY()I",
            at = @At("HEAD"),
            cancellable = true
    )
    private void desertstorms$fakeBlockY(
            CallbackInfoReturnable<Integer> cir
    ) {
        if (
                StormCoordinateScrambler.shouldSpoof(
                        (Entity) (Object) this
                )
        ) {
            cir.setReturnValue(
                    StormCoordinateScrambler.getFakeBlockY()
            );
        }
    }

    @Inject(
            method = "getBlockZ()I",
            at = @At("HEAD"),
            cancellable = true
    )
    private void desertstorms$fakeBlockZ(
            CallbackInfoReturnable<Integer> cir
    ) {
        if (
                StormCoordinateScrambler.shouldSpoof(
                        (Entity) (Object) this
                )
        ) {
            cir.setReturnValue(
                    StormCoordinateScrambler.getFakeBlockZ()
            );
        }
    }
}
