package com.BreadRes.DesertStorms.mixin.client;

import com.BreadRes.DesertStorms.client.StormCoordinateScrambler;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiCoordinateScopeMixin {

    @Inject(
            method = "render",
            at = @At("HEAD")
    )
    private void desertstorms$beginCoordinateSpoof(
            GuiGraphics graphics,
            DeltaTracker deltaTracker,
            CallbackInfo ci
    ) {
        StormCoordinateScrambler.beginHudScope();
    }

    @Inject(
            method = "render",
            at = @At("RETURN")
    )
    private void desertstorms$endCoordinateSpoof(
            GuiGraphics graphics,
            DeltaTracker deltaTracker,
            CallbackInfo ci
    ) {
        StormCoordinateScrambler.endHudScope();
    }
}
