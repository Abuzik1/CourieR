package com.courier.thermobag.client;

import com.courier.thermobag.ThermoBagMod;
import com.courier.thermobag.item.ThermoBagItem;
import com.courier.thermobag.network.NetworkHandler;
import com.courier.thermobag.network.packet.C2SEquipBagPacket;
import com.courier.thermobag.network.packet.C2SOpenBagPacket;
import com.courier.thermobag.network.packet.C2SUnequipBagPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ContainerScreenEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = ThermoBagMod.MODID, value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ClientEvents {
    private static final int CHEST_SLOT_X = 8;
    private static final int CHEST_SLOT_Y = 26;
    private static final int SLOT_SIZE = 16;

    /** Prevents the same V press that closed the screen from reopening it. */
    private static boolean suppressOpenUntilRelease;

    private ClientEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen != null || minecraft.player == null) {
            return;
        }

        if (suppressOpenUntilRelease) {
            KeyBindings.OPEN_BAG.consumeClick();
            if (!KeyBindings.OPEN_BAG.isDown()) {
                suppressOpenUntilRelease = false;
            }
        } else if (KeyBindings.OPEN_BAG.consumeClick()) {
            InteractionHand hand = null;
            if (minecraft.player.getMainHandItem().getItem() instanceof ThermoBagItem) {
                hand = InteractionHand.MAIN_HAND;
            } else if (minecraft.player.getOffhandItem().getItem() instanceof ThermoBagItem) {
                hand = InteractionHand.OFF_HAND;
            }
            // A bag in a hand opens that bag; otherwise the server opens the bag
            // currently worn on the back (so V works without holding the bag).
            NetworkHandler.sendToServer(hand != null
                    ? new C2SOpenBagPacket(hand)
                    : C2SOpenBagPacket.equipped());
        }
        if (KeyBindings.UNEQUIP_BAG.consumeClick()) {
            NetworkHandler.sendToServer(new C2SUnequipBagPacket());
        }
    }

    /**
     * V toggles the bag UI closed as well. Screens normally swallow key mappings,
     * so the close half of the toggle is handled at the screen key-press level.
     */
    @SubscribeEvent
    public static void onScreenKeyPressed(ScreenEvent.KeyPressed.Pre event) {
        if (event.getScreen() instanceof ThermoBagScreen
                && KeyBindings.OPEN_BAG.matches(event.getKeyCode(), event.getScanCode())) {
            event.getScreen().onClose();
            suppressOpenUntilRelease = true;
            // Drop any click recorded while the screen was open so the next tick
            // does not immediately reopen the bag.
            KeyBindings.OPEN_BAG.consumeClick();
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onMousePressed(ScreenEvent.MouseButtonPressed.Pre event) {
        if (event.getButton() != GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            return;
        }
        Screen screen = event.getScreen();
        if (!(screen instanceof InventoryScreen inventoryScreen)) {
            return;
        }
        ItemStack carried = inventoryScreen.getMenu().getCarried();
        if (!(carried.getItem() instanceof ThermoBagItem)) {
            return;
        }

        int guiLeft = inventoryScreen.getGuiLeft();
        int guiTop = inventoryScreen.getGuiTop();
        double mouseX = event.getMouseX();
        double mouseY = event.getMouseY();
        boolean overChestSlot = mouseX >= guiLeft + CHEST_SLOT_X
                && mouseX < guiLeft + CHEST_SLOT_X + SLOT_SIZE
                && mouseY >= guiTop + CHEST_SLOT_Y
                && mouseY < guiTop + CHEST_SLOT_Y + SLOT_SIZE;
        if (!overChestSlot) {
            return;
        }

        event.setCanceled(true);
        NetworkHandler.sendToServer(new C2SEquipBagPacket());
    }

    /**
     * The equipped bag lives in a capability, not in the real chest slot, so an
     * empty chest slot would otherwise look empty even though the bag is worn.
     * Draw the bag item as a ghost icon in that slot. A real chestplate always
     * wins; the overlay only fills the otherwise-empty slot.
     */
    @SubscribeEvent
    public static void onContainerForeground(ContainerScreenEvent.Render.Foreground event) {
        if (!(event.getContainerScreen() instanceof InventoryScreen screen)) {
            return;
        }
        ItemStack bag = ClientBagData.getSelf();
        if (bag.isEmpty()) {
            return;
        }
        Slot chestSlot = screen.getMenu().getSlot(6);
        if (chestSlot == null || chestSlot.hasItem()) {
            return;
        }
        GuiGraphics guiGraphics = event.getGuiGraphics();
        guiGraphics.renderItem(bag,
                screen.getGuiLeft() + chestSlot.x,
                screen.getGuiTop() + chestSlot.y);
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientBagData.clear();
        ClientHighlightData.clear();
    }
}
