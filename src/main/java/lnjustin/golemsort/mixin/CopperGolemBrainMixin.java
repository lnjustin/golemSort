package lnjustin.golemsort.mixin;

import lnjustin.golemsort.SmartCopperGolemTasks;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.passive.CopperGolemBrain;
import net.minecraft.entity.passive.CopperGolemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CopperGolemBrain.class)
public class CopperGolemBrainMixin {
	@Inject(method = "addIdleActivities", at = @At("HEAD"), cancellable = true)
	private static void golemsort$addSmartIdleActivities(Brain<CopperGolemEntity> brain, CallbackInfo ci) {
		SmartCopperGolemTasks.addIdleActivities(brain);
		ci.cancel();
	}
}
