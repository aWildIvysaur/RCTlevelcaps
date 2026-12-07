package local.rctlevelcapcommand.mixin;

import com.gitlab.srcmc.rctmod.api.utils.LevelUtils;
import local.rctlevelcapcommand.data.CapAttachments;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = LevelUtils.class, remap = false)
public abstract class LevelUtilsMixin {
    @Inject(
            method = "levelCap(Lnet/minecraft/world/entity/player/Player;)I",
            at = @At("RETURN"),
            cancellable = true,
            remap = false)
    private static void rctlevelcapcommand$overrideCap(
            Player player,
            CallbackInfoReturnable<Integer> callback) {
        if (player instanceof ServerPlayer serverPlayer) {
            int override = serverPlayer.getData(CapAttachments.LEVEL_CAP_OVERRIDE.get());
            if (override >= 1 && override <= 100) {
                callback.setReturnValue(override);
                return;
            }

            int cap = callback.getReturnValueI();
            if (cap > 0) {
                int offset = serverPlayer.getData(CapAttachments.LEVEL_CAP_OFFSET.get());
                if (offset != 0) {
                    long adjustedCap = (long) cap + offset;
                    callback.setReturnValue((int) Math.max(1, Math.min(100, adjustedCap)));
                }
            }
        }
    }
}
