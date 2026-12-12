package com.courier.thermobag.item;

import com.courier.thermobag.client.CourierSuitArmorModel;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

/**
 * Yellow courier vest. It occupies the chest armour slot and uses a custom
 * armour model with a hood, plus a 3D model for the inventory icon.
 *
 * <p>The Speed / Resistance / Haste effects are managed by
 * {@code CourierSuitEffects} on the server so they exist exactly while the
 * suit is worn and can be removed immediately when it is taken off.</p>
 */
public class CourierSuitItem extends ArmorItem {
    public CourierSuitItem(Properties properties) {
        super(CourierArmorMaterial.INSTANCE, ArmorItem.Type.CHESTPLATE, properties);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private CourierSuitArmorModel armorModel;

            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack,
                                                          EquipmentSlot slot,
                                                          HumanoidModel<?> original) {
                if (slot != EquipmentSlot.CHEST) {
                    return original;
                }
                if (this.armorModel == null) {
                    this.armorModel = new CourierSuitArmorModel(
                            Minecraft.getInstance().getEntityModels()
                                    .bakeLayer(CourierSuitArmorModel.LAYER));
                }
                return this.armorModel;
            }

            /**
             * Forge's default implementation copies the visibility flags from
             * the vanilla chest model onto the custom model. That hides the
             * head and legs, which the courier suit also needs, so restore
             * them after copying the pose.
             */
            @Override
            public Model getGenericArmorModel(LivingEntity entity, ItemStack stack,
                                              EquipmentSlot slot, HumanoidModel<?> original) {
                HumanoidModel<?> model = getHumanoidArmorModel(entity, stack, slot, original);
                if (model != original) {
                    ForgeHooksClient.copyModelProperties(original, model);
                    model.head.visible = true;
                    model.rightLeg.visible = true;
                    model.leftLeg.visible = true;
                }
                return model;
            }
        });
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip,
                                TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.thermobag.courier_suit.effects")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.thermobag.courier_suit.slot")
                .withStyle(ChatFormatting.DARK_GRAY));
        super.appendHoverText(stack, level, tooltip, flag);
    }
}
