package kbmod.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.util.Random;
import kbmod.Config;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LivingEntity.class)
public abstract class KnockbackMixin {
    @WrapMethod(method = "knockback")
    private void kbdisplacement$redirect(double strength, double x, double z, Operation<Void> original) {
        LivingEntity self = (LivingEntity) (Object) this;
        // Only touch knockback on things a player recently hit, on the server side
        if (self.level().isClientSide() || !Config.enabled || !(self.getLastHurtByMob() instanceof Player)) {
            original.call(strength, x, z);
            return;
        }
        Config.reload();
        double degrees = switch (Config.mode) {
            case "angle" -> Config.angle;
            case "pull" -> 180;
            // same seed within a tick, so a sprint hit's two knockbacks agree
            case "random" -> new Random((self.level().getGameTime() * 31 + self.getId()) * 0x9E3779B97F4A7C15L).nextDouble() * 360;
            default -> 0;
        };
        double r = Math.toRadians(degrees);
        original.call(strength, x * Math.cos(r) - z * Math.sin(r), x * Math.sin(r) + z * Math.cos(r));
    }
}
