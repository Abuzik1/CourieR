package com.courier.thermobag.client;

import com.courier.thermobag.ThermoBagMod;
import com.courier.thermobag.bag.VillagerOrder;
import com.courier.thermobag.menu.ThermoBagMenu;
import com.courier.thermobag.menu.ThermoBagSlot;
import com.courier.thermobag.network.NetworkHandler;
import com.courier.thermobag.network.packet.C2SCancelOrderPacket;
import com.courier.thermobag.network.packet.C2SSubmitOrdersPacket;
import com.courier.thermobag.network.packet.C2STakeOrderPacket;
import com.courier.thermobag.network.packet.C2SUnequipBagPacket;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.ArrayList;
import java.util.List;

public class ThermoBagScreen extends AbstractContainerScreen<ThermoBagMenu> {
    private static final ResourceLocation TEXTURE_WHITE =
            new ResourceLocation(ThermoBagMod.MODID, "textures/gui/thermo_bag.png");
    private static final ResourceLocation TEXTURE_RED =
            new ResourceLocation(ThermoBagMod.MODID, "textures/gui/thermo_bag_red.png");
    private static final ResourceLocation TEXTURE_YELLOW =
            new ResourceLocation(ThermoBagMod.MODID, "textures/gui/thermo_bag_yellow.png");

    private static final int ORDER_COLUMN_1 = 12;
    private static final int ORDER_COLUMN_2 = 92;
    private static final int ORDER_ROW_1 = 60;
    private static final int ORDER_ROW_STEP = 9;

    private Button actionButton;
    private Button cancelButton;
    private Button unequipButton;

    public ThermoBagScreen(ThermoBagMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 198;
        this.inventoryLabelY = 10000;
        this.titleLabelY = 10000;
    }

    @Override
    protected void init() {
        super.init();
        this.actionButton = Button.builder(Component.translatable("gui.thermobag.submit"), button -> {
            if (this.menu.getOrders().isEmpty()) {
                NetworkHandler.sendToServer(new C2STakeOrderPacket(this.menu.containerId));
            } else {
                NetworkHandler.sendToServer(new C2SSubmitOrdersPacket(this.menu.containerId));
            }
        }).bounds(this.leftPos + 8, this.topPos + 98, 80, 16).build();
        this.addRenderableWidget(this.actionButton);

        this.cancelButton = new CancelOrderButton(this.leftPos + 8, this.topPos + 80,
                this.imageWidth - 16, 16,
                Component.translatable("gui.thermobag.cancel").withStyle(ChatFormatting.RED),
                button -> NetworkHandler.sendToServer(new C2SCancelOrderPacket(this.menu.containerId)));
        this.cancelButton.visible = false;
        this.addRenderableWidget(this.cancelButton);

        if (this.menu.hasEquippedBag()) {
            this.unequipButton = Button.builder(Component.translatable("gui.thermobag.unequip"), button ->
                            NetworkHandler.sendToServer(new C2SUnequipBagPacket()))
                    .bounds(this.leftPos + 92, this.topPos + 98, 76, 16)
                    .build();
            this.addRenderableWidget(this.unequipButton);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.updateButtons();
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    private void updateButtons() {
        if (this.actionButton != null) {
            List<VillagerOrder> orders = this.menu.getOrders();
            if (orders.isEmpty() && this.menu.hasVillagerContext()) {
                this.actionButton.setMessage(Component.translatable("gui.thermobag.take"));
                this.actionButton.active = true;
            } else {
                this.actionButton.setMessage(Component.translatable("gui.thermobag.submit"));
                this.actionButton.active = this.menu.hasVillagerContext()
                        && this.menu.hasReadyOrdersForVillager();
            }
        }
        if (this.cancelButton != null) {
            // The button sits at the bottom of the order panel. It is only shown
            // for the normal one-active-order case, so it can never cover a
            // second order label.
            this.cancelButton.visible = this.menu.getOrders().size() == 1;
            this.cancelButton.active = this.cancelButton.visible;
        }
    }

    private ResourceLocation textureForColor() {
        return switch (this.menu.getColorIndex()) {
            case 1 -> TEXTURE_RED;
            case 2 -> TEXTURE_YELLOW;
            default -> TEXTURE_WHITE;
        };
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        // The 6-argument blit assumes a 256x256 sheet, which stretched this
        // 176x198 texture and pushed every painted slot away from its real slot.
        guiGraphics.blit(this.textureForColor(), this.leftPos, this.topPos, 0, 0,
                this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int innerLeft = 8;
        int innerRight = this.imageWidth - 8;

        String title = this.title.getString();
        title = this.font.plainSubstrByWidth(title, innerRight - innerLeft);
        guiGraphics.drawString(this.font, title, innerLeft, 6, 0x404040, false);

        String colorName = Component.translatable(this.menu.getColorNameKey()).getString();
        int colorX = innerLeft + this.font.width(title) + 6;
        int colorSpace = innerRight - colorX;
        if (colorSpace > 12) {
            colorName = this.font.plainSubstrByWidth(colorName, colorSpace);
            guiGraphics.drawString(this.font, colorName, colorX, 6, 0x707070, false);
        }

        List<Integer> slots = new ArrayList<>();
        for (int slot = 0; slot < ThermoBagMenu.BAG_SLOTS; slot++) {
            if (this.menu.getOrder(slot) != null) {
                slots.add(slot);
            }
        }
        if (slots.isEmpty()) {
            String empty = Component.translatable("gui.thermobag.no_orders").getString();
            empty = this.font.plainSubstrByWidth(empty, this.imageWidth - ORDER_COLUMN_1 - 8);
            guiGraphics.drawString(this.font, empty, ORDER_COLUMN_1, ORDER_ROW_1, 0x808080, false);
            return;
        }

        int y = ORDER_ROW_1;
        for (int i = 0; i < slots.size(); i += 2) {
            int rowLines = 1;
            for (int column = 0; column < 2 && i + column < slots.size(); column++) {
                int slot = slots.get(i + column);
                int x = column == 0 ? ORDER_COLUMN_1 : ORDER_COLUMN_2;
                int width = column == 0
                        ? ORDER_COLUMN_2 - ORDER_COLUMN_1 - 4
                        : this.imageWidth - ORDER_COLUMN_2 - 8;
                rowLines = Math.max(rowLines,
                        this.drawOrderLabel(guiGraphics, slot, x, y, width));
            }
            y += rowLines * ORDER_ROW_STEP + 2;
        }
    }

    /**
     * Draws one order label. The quantity is pinned to the top-right corner so
     * it is always fully visible. The item name wraps on whole-word boundaries:
     * a word that does not fit is moved to the next line as a whole. If two
     * lines are still not enough, the second line is abbreviated.
     *
     * @return number of text lines used by this order
     */
    private int drawOrderLabel(GuiGraphics guiGraphics, int slot, int x, int y, int width) {
        VillagerOrder order = this.menu.getOrder(slot);
        if (order == null) {
            return 1;
        }

        int collected = this.menu.getCollected(slot);
        int color = collected >= order.getRequired() ? 0x2E7D32 : 0x404040;
        String quantity = collected + "/" + order.getRequired();
        String name = order.getItemStack().getHoverName().getString();

        int quantityWidth = this.font.width(quantity);
        int firstLineWidth = Math.max(1, width - quantityWidth - 4);
        String[] lines = this.wrapOrderName(name, firstLineWidth, width);

        guiGraphics.drawString(this.font, quantity, x + width - quantityWidth, y, color, false);
        guiGraphics.drawString(this.font, lines[0], x, y, color, false);
        if (!lines[1].isEmpty()) {
            guiGraphics.drawString(this.font, lines[1], x, y + ORDER_ROW_STEP, color, false);
            return 2;
        }
        return 1;
    }

    /**
     * Splits a name into at most two lines on word boundaries. The first line
     * leaves room for the quantity in the top-right corner. If the whole name
     * still does not fit, the second line is cut short with an ellipsis.
     */
    private String[] wrapOrderName(String name, int firstLineWidth, int fullWidth) {
        List<String> words = new ArrayList<>();
        for (String word : name.trim().split("\\s+")) {
            if (!word.isEmpty()) {
                words.add(word);
            }
        }
        if (words.isEmpty()) {
            return new String[]{"", ""};
        }

        int index = 0;
        StringBuilder first = new StringBuilder();
        while (index < words.size()) {
            String candidate = first.length() == 0
                    ? words.get(index)
                    : first + " " + words.get(index);
            if (this.font.width(candidate) > firstLineWidth) {
                break;
            }
            first.setLength(0);
            first.append(candidate);
            index++;
        }

        StringBuilder second = new StringBuilder();
        while (index < words.size()) {
            String candidate = second.length() == 0
                    ? words.get(index)
                    : second + " " + words.get(index);
            if (this.font.width(candidate) > fullWidth) {
                break;
            }
            second.setLength(0);
            second.append(candidate);
            index++;
        }

        String secondLine = second.toString();
        if (index < words.size()) {
            StringBuilder rest = new StringBuilder(secondLine);
            for (int i = index; i < words.size(); i++) {
                if (rest.length() > 0) {
                    rest.append(' ');
                }
                rest.append(words.get(i));
            }
            secondLine = this.abbreviate(rest.toString(), fullWidth);
        }

        return new String[]{first.toString(), secondLine};
    }

    private String abbreviate(String text, int width) {
        if (this.font.width(text) <= width) {
            return text;
        }
        String ellipsis = "…";
        int available = width - this.font.width(ellipsis);
        if (available <= 0) {
            return this.font.plainSubstrByWidth(text, width);
        }
        return this.font.plainSubstrByWidth(text, available) + ellipsis;
    }

    @Override
    protected void renderTooltip(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (this.hoveredSlot instanceof ThermoBagSlot bagSlot) {
            int slot = bagSlot.getContainerSlot();
            VillagerOrder order = this.menu.getOrder(slot);
            if (order != null) {
                guiGraphics.renderComponentTooltip(this.font, this.buildOrderTooltip(order, slot), mouseX, mouseY);
                return;
            }
        }
        super.renderTooltip(guiGraphics, mouseX, mouseY);
    }

    private List<Component> buildOrderTooltip(VillagerOrder order, int slot) {
        List<Component> tooltip = new ArrayList<>();
        int collected = this.menu.getCollected(slot);
        int remaining = Math.max(0, order.getRequired() - collected);

        tooltip.add(Component.translatable("tooltip.thermobag.order_header",
                order.getItemStack().getHoverName()).withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.thermobag.required", order.getRequired())
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.thermobag.collected", collected)
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.thermobag.remaining", remaining)
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.thermobag.villager", order.getVillagerName())
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.thermobag.reward", order.getReward())
                .withStyle(ChatFormatting.GREEN));
        tooltip.add(collected >= order.getRequired()
                ? Component.translatable("tooltip.thermobag.status.ready").withStyle(ChatFormatting.GREEN)
                : Component.translatable("tooltip.thermobag.status.active").withStyle(ChatFormatting.YELLOW));
        return tooltip;
    }

    /**
     * Normal button with a red frame and red caption, making the destructive
     * "cancel order" action clearly distinguishable from the other controls.
     */
    private static final class CancelOrderButton extends Button {
        private CancelOrderButton(int x, int y, int width, int height, Component message,
                                  Button.OnPress onPress) {
            super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
        }

        @Override
        protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);
            int x = this.getX();
            int y = this.getY();
            int right = x + this.getWidth();
            int bottom = y + this.getHeight();
            int color = 0xFFB00020;
            guiGraphics.fill(x, y, right, y + 1, color);
            guiGraphics.fill(x, bottom - 1, right, bottom, color);
            guiGraphics.fill(x, y + 1, x + 1, bottom - 1, color);
            guiGraphics.fill(right - 1, y + 1, right, bottom - 1, color);
        }
    }
}
