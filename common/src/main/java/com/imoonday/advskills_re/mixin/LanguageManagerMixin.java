package com.imoonday.advskills_re.mixin;

import com.imoonday.advskills_re.client.ClientEventHandler;
import net.minecraft.client.resource.language.LanguageManager;
import net.minecraft.resource.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LanguageManager.class)
public class LanguageManagerMixin {

    @Inject(method = "reload", at = @At("TAIL"))
    private void reload(ResourceManager manager, CallbackInfo ci) {
        ClientEventHandler.onLanguageReload();
    }
}
