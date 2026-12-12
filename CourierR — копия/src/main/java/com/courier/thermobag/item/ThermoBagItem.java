package com.courier.thermobag.item;

import com.courier.thermobag.client.BagItemRenderer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

public class ThermoBagItem extends Item implements Equipable {
    private final BagColor color;

    public ThermoBagItem(Properties properties, BagColor color) {
        super(properties);
        this.color = color;
    }

    public BagColor getBagColor() {
        return this.color;
    }

    public static int colorIndex(ItemStack stack) {
        return stack.getItem() instanceof ThermoBagItem bag ? bag.color.ordinal() : 0;
    }

    public static BagColor colorFromIndex(int index) {
        BagColor[] values = BagColor.values();
        return values[Math.max(0, Math.min(values.length - 1, index))];
    }

    @Override
    public EquipmentSlot getEquipmentSlot() {
        // Makes the chest armour slot accept the bag, so it can be put on from
        // inventory -> chest slot and by shift-clicking it in the inventory.
        return EquipmentSlot.CHEST;
    }

    @Override
    public SoundEvent getEquipSound() {
        return SoundEvents.ARMOR_EQUIP_LEATHER;
    }

    /**
     * The item uses a real 3D backpack model both in the inventory/hand and in
     * the world. The renderer is created lazily because item registration runs
     * before the client model layers are available.
     */
    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private BagItemRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (this.renderer == null) {
                    this.renderer = new BagItemRenderer();
                }
                return this.renderer;
            }
        });
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (player.isSpectator() || !player.isAlive()) {
            return InteractionResultHolder.pass(stack);
        }
        if (!player.isShiftKeyDown()) {
            return InteractionResultHolder.pass(stack);
        }

        if (!level.isClientSide) {
            if (!(player instanceof ServerPlayer serverPlayer)) {
                return InteractionResultHolder.pass(stack);
            }
            if (!BagEquipHelper.equip(serverPlayer, stack)) {
                return InteractionResultHolder.fail(stack);
            }
            stack.shrink(1);
        }

        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.thermobag.hint_open").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.thermobag.hint_equip").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("tooltip.thermobag.hint_orders").withStyle(ChatFormatting.DARK_GRAY));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
