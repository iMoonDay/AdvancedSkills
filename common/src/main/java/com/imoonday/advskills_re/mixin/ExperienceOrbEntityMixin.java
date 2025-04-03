package com.imoonday.advskills_re.mixin;

import com.imoonday.advskills_re.config.WorldConfig;
import com.imoonday.advskills_re.util.PlayerUtilsKt;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ExperienceOrbEntity.class)
public class ExperienceOrbEntityMixin {

    @Shadow
    private int amount;

    @Inject(method = "onPlayerCollision", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/PlayerEntity;addExperience(I)V", shift = At.Shift.AFTER))
    private void onPlayerCollision(PlayerEntity player, CallbackInfo ci) {
        WorldConfig worldConfig = WorldConfig.get();
        if (worldConfig.getSkillXpOnlyFromExperienceOrb()) {
            PlayerUtilsKt.addSkillExp(player, this.amount);
        }
    }
}
