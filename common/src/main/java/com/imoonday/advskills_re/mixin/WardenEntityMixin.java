package com.imoonday.advskills_re.mixin;

import com.imoonday.advskills_re.init.ModEffectsKt;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.WardenEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WardenEntity.class)
public class WardenEntityMixin {

    @Inject(method = "isValidTarget", at = @At("RETURN"), cancellable = true)
    public void advskills_re$isValidTarget(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        WardenEntity warden = (WardenEntity) (Object) this;
        if (cir.getReturnValue() && ModEffectsKt.isSilenced(warden)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "addDarknessToClosePlayers", at = @At("HEAD"), cancellable = true)
    private static void advskills_re$addDarknessToClosePlayers(ServerWorld world, Vec3d pos, Entity entity, int range, CallbackInfo ci) {
        if (entity instanceof LivingEntity living && ModEffectsKt.isSilenced(living)) {
            ci.cancel();
        }
    }
}
