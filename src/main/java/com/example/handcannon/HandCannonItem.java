package com.example.handcannon;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

public class HandCannonItem extends Item {
    private static final String TAG_AMMO = "Ammo";
    private static final int MAX_AMMO = 6;
    private static final int RELOAD_TICKS = 40;

    public HandCannonItem(Properties properties) {
        super(properties);
    }


    @Override
    public void inventoryTick(ItemStack stack, Level level, net.minecraft.world.entity.Entity entity, int slotId, boolean isSelected) {
        if (!stack.getOrCreateTag().contains(TAG_AMMO)) {
            setAmmo(stack, MAX_AMMO);
        }
        super.inventoryTick(stack, level, entity, slotId, isSelected);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        int ammo = getAmmo(stack);

        if (player.isCrouching() && ammo < MAX_AMMO) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }

        if (ammo <= 0) {
            if (!level.isClientSide) {
                level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.8F, 0.8F);
            }
            return InteractionResultHolder.fail(stack);
        }

        if (!level.isClientSide) {
            setAmmo(stack, ammo - 1);
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.6F, 1.6F);
        }

        player.getCooldowns().addCooldown(this, 8);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void onUseTick(Level level, LivingEntity livingEntity, ItemStack stack, int remainingUseDuration) {
        if (!(livingEntity instanceof Player player) || !player.isCrouching()) {
            return;
        }

        int elapsed = getUseDuration(stack) - remainingUseDuration;
        if (!level.isClientSide && (elapsed == 12 || elapsed == 26 || elapsed == 36)) {
            level.playSound(null, player.getX(), player.getY() + 0.8D, player.getZ(), SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.PLAYERS, 0.5F, 1.4F);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        if (livingEntity instanceof Player player && player.isCrouching()) {
            if (!level.isClientSide) {
                setAmmo(stack, MAX_AMMO);
                level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.CROSSBOW_LOADING_END, SoundSource.PLAYERS, 0.9F, 1.0F);
            }
            return stack;
        }
        return super.finishUsingItem(stack, level, livingEntity);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return RELOAD_TICKS;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * getAmmo(stack) / MAX_AMMO);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0xB78A4A;
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public boolean applyForgeHandTransform(PoseStack poseStack, net.minecraft.client.player.LocalPlayer player,
                                                    HumanoidArm arm, ItemStack itemInHand, float partialTick,
                                                    float equipProcess, float swingProcess) {
                if (!player.isUsingItem() || player.getUseItem() != itemInHand || !player.isCrouching()) {
                    return false;
                }

                float progress = 1.0F - (player.getUseItemRemainingTicks() - partialTick) / (float) RELOAD_TICKS;
                animateManualReload(poseStack, arm, progress);
                return true;
            }
        });
    }

    private static void animateManualReload(PoseStack poseStack, HumanoidArm arm, float progress) {
        float dir = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;

        if (progress < 0.33F) {
            float t = progress / 0.33F;
            poseStack.translate(dir * Mth.lerp(t, 0.05F, 0.32F), Mth.lerp(t, -0.08F, -0.22F), Mth.lerp(t, -0.1F, -0.24F));
            poseStack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(Mth.lerp(t, 0.0F, -68.0F)));
            poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(dir * Mth.lerp(t, 0.0F, 24.0F)));
        } else if (progress < 0.78F) {
            float t = (progress - 0.33F) / 0.45F;
            float bob = Mth.sin(t * (float) Math.PI * 3.0F) * 0.015F;
            poseStack.translate(dir * 0.32F, -0.22F + bob, -0.24F);
            poseStack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-68.0F + Mth.sin(t * (float) Math.PI * 2.0F) * 5.0F));
            poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(dir * 24.0F));
            poseStack.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(dir * Mth.sin(t * (float) Math.PI * 6.0F) * 7.0F));
        } else {
            float t = (progress - 0.78F) / 0.22F;
            poseStack.translate(dir * Mth.lerp(t, 0.32F, 0.0F), Mth.lerp(t, -0.22F, 0.0F), Mth.lerp(t, -0.24F, 0.0F));
            poseStack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(Mth.lerp(t, -68.0F, 0.0F)));
            poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(dir * Mth.lerp(t, 24.0F, 0.0F)));
        }
    }

    private static int getAmmo(ItemStack stack) {
        return stack.getOrCreateTag().getInt(TAG_AMMO);
    }

    private static void setAmmo(ItemStack stack, int ammo) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putInt(TAG_AMMO, Mth.clamp(ammo, 0, MAX_AMMO));
    }
}
