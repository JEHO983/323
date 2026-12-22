package com.example.katana;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;

public class KatanaItem extends SwordItem {
	public KatanaItem(Properties properties) {
		// 공격력 = 3 + 철 등급 보너스(2) + 기본 1 = 6, 공격속도 = 4 - 2.4 = 1.6/초 (약 12.5틱)
		super(Tiers.IRON, properties.attributes(SwordItem.createAttributes(Tiers.IRON, 3, -2.4f)));
	}

	public static boolean isKatana(ItemStack stack) {
		return stack.getItem() instanceof KatanaItem;
	}
}
