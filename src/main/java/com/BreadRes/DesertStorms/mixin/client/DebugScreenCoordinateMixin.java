package com.BreadRes.DesertStorms.mixin.client;

import com.BreadRes.DesertStorms.client.StormCoordinateScrambler;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Mixin(DebugScreenOverlay.class)
public abstract class DebugScreenCoordinateMixin {

    @Inject(
            method = "getGameInformation",
            at = @At("RETURN"),
            cancellable = true
    )
    private void desertstorms$scrambleGameInformation(
            CallbackInfoReturnable<List<String>> cir
    ) {
        if (!StormCoordinateScrambler.shouldInterfere()) {
            return;
        }

        List<String> lines =
                new ArrayList<>(
                        cir.getReturnValue()
                );

        double x =
                StormCoordinateScrambler.getFakeX();

        double y =
                StormCoordinateScrambler.getFakeY();

        double z =
                StormCoordinateScrambler.getFakeZ();

        int bx =
                StormCoordinateScrambler.getFakeBlockX();

        int by =
                StormCoordinateScrambler.getFakeBlockY();

        int bz =
                StormCoordinateScrambler.getFakeBlockZ();

        int cx =
                bx >> 4;

        int cy =
                by >> 4;

        int cz =
                bz >> 4;

        int rx =
                cx >> 5;

        int rz =
                cz >> 5;

        for (
                int i = 0;
                i < lines.size();
                i++
        ) {
            String line =
                    lines.get(i);

            if (line.startsWith("XYZ:")) {
                lines.set(
                        i,
                        String.format(
                                Locale.ROOT,
                                "XYZ: %.3f / %.5f / %.3f",
                                x,
                                y,
                                z
                        )
                );
                continue;
            }

            if (line.startsWith("Block:")) {
                lines.set(
                        i,
                        String.format(
                                Locale.ROOT,
                                "Block: %d %d %d [%d %d %d]",
                                bx,
                                by,
                                bz,
                                Math.floorMod(
                                        bx,
                                        16
                                ),
                                Math.floorMod(
                                        by,
                                        16
                                ),
                                Math.floorMod(
                                        bz,
                                        16
                                )
                        )
                );
                continue;
            }

            if (line.startsWith("Chunk:")) {
                lines.set(
                        i,
                        String.format(
                                Locale.ROOT,
                                "Chunk: %d %d %d [%d %d in r.%d.%d.mca]",
                                cx,
                                cy,
                                cz,
                                Math.floorMod(
                                        cx,
                                        32
                                ),
                                Math.floorMod(
                                        cz,
                                        32
                                ),
                                rx,
                                rz
                        )
                );
            }
        }

        cir.setReturnValue(
                lines
        );
    }

    @Inject(
            method = "getSystemInformation",
            at = @At("RETURN"),
            cancellable = true
    )
    private void desertstorms$scrambleSystemInformation(
            CallbackInfoReturnable<List<String>> cir
    ) {
        if (!StormCoordinateScrambler.shouldInterfere()) {
            return;
        }

        List<String> lines =
                new ArrayList<>(
                        cir.getReturnValue()
                );

        int bx =
                StormCoordinateScrambler.getFakeBlockX();

        int by =
                StormCoordinateScrambler.getFakeBlockY();

        int bz =
                StormCoordinateScrambler.getFakeBlockZ();

        for (
                int i = 0;
                i < lines.size();
                i++
        ) {
            String line =
                    lines.get(i);

            if (
                    line.startsWith("Targeted Block:")
                            || line.startsWith("Targeted Fluid:")
                            || line.startsWith("Looking at block:")
                            || line.startsWith("Looking at fluid:")
            ) {
                int colon =
                        line.indexOf(':');

                if (colon >= 0) {
                    lines.set(
                            i,
                            line.substring(
                                    0,
                                    colon + 1
                            )
                                    + " "
                                    + bx
                                    + ", "
                                    + by
                                    + ", "
                                    + bz
                    );
                }
            }
        }

        cir.setReturnValue(
                lines
        );
    }
}
