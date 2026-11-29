package page.langeweile.pause_music_on_pause.mixin.fixes;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class GuiMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@Inject(method = "setScreen", at = @At("TAIL"))
	private void fixSilence(Screen screen, CallbackInfo ci) {
		if (screen != null && !screen.isPauseScreen()) {
			this.minecraft.getSoundManager().resume();
		}
	}
}
