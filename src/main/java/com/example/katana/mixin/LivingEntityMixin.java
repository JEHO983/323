package com.example.katana.mixin;

import com.example.katana.KatanaItem;
import com.example.katana.KatanaSwing;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** 카타나를 들고 있으면 스윙 길이를 6틱 -> 12틱으로 늘려서 애니메이션을 구현할 시간을 확보한다. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	@Inject(method = "getCurrentSwingDuration", at = @At("HEAD"), cancellable = true)
	private void katana$swingDuration(CallbackInfoReturnable<Integer> cir) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (KatanaItem.isKatana(self.getMainHandItem())) {
			cir.setReturnValue(KatanaSwing.SWING_TICKS);
		}
	}
}
