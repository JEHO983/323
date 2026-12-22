package com.example.katana.client.mixin;

import com.example.katana.KatanaItem;
import com.example.katana.KatanaSwing;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 1인칭에서 카타나 스윙 시 바닐라 스윙 변환을 우리 키프레임으로 대체한다. */
@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
	@Shadow
	public abstract void renderItem(LivingEntity entity, ItemStack stack, ItemDisplayContext context,
									boolean leftHand, PoseStack poseStack, MultiBufferSource buffer, int light);

	@Inject(method = "renderArmWithItem", at = @At("HEAD"), cancellable = true)
	private void katana$renderSwing(AbstractClientPlayer player, float partialTicks, float pitch,
									InteractionHand hand, float swingProgress, ItemStack stack,
									float equippedProgress, PoseStack poseStack, MultiBufferSource buffer,
									int light, CallbackInfo ci) {
		if (hand != InteractionHand.MAIN_HAND || swingProgress <= 0f
				|| !KatanaItem.isKatana(stack) || player.isUsingItem()) {
			return;
		}

		boolean right = player.getMainArm() == HumanoidArm.RIGHT;
		float s = right ? 1f : -1f;
		float[] k = new float[KatanaSwing.N];
		KatanaSwing.sample(swingProgress, k);

		// 바닐라 기본 손 위치 (장착 진행도는 무시해서 공격 쿨다운 때 칼이 내려가지 않게 함)
		poseStack.translate(s * 0.56f, -0.52f, -0.72f);
		// 키프레임 이동/회전
		poseStack.translate(s * k[KatanaSwing.FP_X], k[KatanaSwing.FP_Y], k[KatanaSwing.FP_Z]);
		poseStack.mulPose(Axis.ZP.rotation(s * k[KatanaSwing.FP_RZ]));
		poseStack.mulPose(Axis.XP.rotation(k[KatanaSwing.FP_RX]));
		poseStack.mulPose(Axis.YP.rotation(s * k[KatanaSwing.FP_RY]));

		this.renderItem(player, stack,
				right ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND,
				!right, poseStack, buffer, light);
		ci.cancel();
	}
}
