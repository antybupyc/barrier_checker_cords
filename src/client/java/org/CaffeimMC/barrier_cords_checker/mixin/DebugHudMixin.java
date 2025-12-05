package org.CaffeimMC.barrier_cords_checker.mixin;

import net.minecraft.client.gui.hud.DebugHud;
import org.CaffeimMC.barrier_cords_checker.client.BarrierData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(DebugHud.class)
public class DebugHudMixin {

    @Inject(method = "getRightText", at = @At("RETURN"))
    private void addBarrierInfo(CallbackInfoReturnable<List<String>> cir) {
        if (!BarrierData.isInitialized()) {
            return;
        }

        List<String> list = cir.getReturnValue();

        double center_x = BarrierData.getCenter().x;
        double center_z = BarrierData.getCenter().y;
        double size = BarrierData.getSize();
        double radius = size / 2.0;

        list.add(0, "§2§l[World Border Info]");
        list.add(1, String.format(" Center: X: %.1f, Z: %.1f", center_x, center_z));
        list.add(2, String.format(" Radius: %.1f (Size: %.1f)", radius, size));
        list.add(3, String.format(" North (Z-): %.1f", center_z - radius));
        list.add(4, String.format(" South (Z+): %.1f", center_z + radius));
        list.add(5, String.format(" West (X-): %.1f", center_x - radius));
        list.add(6, String.format(" East (X+): %.1f", center_x + radius));
        list.add(7, "");
    }
}