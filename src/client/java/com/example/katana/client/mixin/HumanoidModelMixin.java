package com.example.katana.client.mixin;

import com.example.katana.KatanaItem;
import com.example.katana.KatanaSwing;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 3인칭(및 다른 플레이어 시점)에서 카타나 스윙 시 몸통과 팔 포즈를 덮어쓴다. */
@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {
	@Shadow @Final public ModelPart body;
	@Shadow @Final public ModelPart rightArm;
	@Shadow @Final public ModelPart leftArm;

	@Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
	private void katana$setupAnim(LivingEntity entity, float limbSwing, float limbSwingAmount,
								  float ageInTicks, float netHeadYaw, float headPitch, CallbackInfo ci) {
		float p = ((HumanoidModel<?>) (Object) this).attackTime;
		if (p <= 0f || entity.swingingArm != InteractionHand.MAIN_HAND
				|| !KatanaItem.isKatana(entity.getMainHandItem())) {
			return;
		}

		boolean right = entity.getMainArm() == HumanoidArm.RIGHT;
		float s = right ? 1f : -1f;
		float[] k = new float[KatanaSwing.N];
		KatanaSwing.sample(p, k);

		// 바닐라가 이미 적용한 몸통 회전을 우리 값으로 교체하고, 반대쪽 팔은 차이만큼 보정
		float vanillaBody = body.yRot;
		float bodyYaw = k[KatanaSwing.BODY_YAW] * s;
		body.yRot = bodyYaw;
		rightArm.z = Mth.sin(bodyYaw) * 5.0f;
		rightArm.x = -Mth.cos(bodyYaw) * 5.0f;
		leftArm.z = -Mth.sin(bodyYaw) * 5.0f;
		leftArm.x = Mth.cos(bodyYaw) * 5.0f;
		float d = bodyYaw - vanillaBody;
		rightArm.yRot += d;
		leftArm.yRot += d;
		leftArm.xRot += d;

		// 칼 든 팔은 키프레임 값으로 완전히 덮어쓴다
		ModelPart swing = right ? rightArm : leftArm;
		swing.xRot = k[KatanaSwing.ARM_PITCH];
		swing.yRot = k[KatanaSwing.ARM_YAW] * s + bodyYaw;
		swing.zRot = k[KatanaSwing.ARM_ROLL] * s;
	}
}
