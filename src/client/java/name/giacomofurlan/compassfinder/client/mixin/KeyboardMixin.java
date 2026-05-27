package name.giacomofurlan.compassfinder.client.mixin;

import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import name.giacomofurlan.compassfinder.client.services.CompassManager;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.player.LocalPlayer;

@Mixin(KeyboardHandler.class)
public class KeyboardMixin {
    // Alternate arrow up/down shortcut
    @Inject(method = "keyPress", cancellable = true, at = @At(value = "FIELD"))
    private void onKey(long window, int action, KeyEvent input, CallbackInfo ci) {
        int key = input.key();
        Boolean forward = null;
        if (key == GLFW.GLFW_KEY_UP) {
            forward = false;
        } else if (key == GLFW.GLFW_KEY_DOWN) {
            forward = true;
        }

        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        if (player == null || forward == null || action == 0) {
            return;
        }

        if (CompassManager.changeCompassPointing(player, forward)) {
            ci.cancel();
        }
    }
}
