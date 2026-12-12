package com.courier.thermobag.network.packet;

import com.courier.thermobag.client.ClientHighlightData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.fml.DistExecutor;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Tells a single player which villager should be outlined. A null id clears the
 * highlight. The outline is rendered only on that player's client.
 */
public class S2CHighlightVillagerPacket {
    @Nullable
    private final UUID villagerId;

    public S2CHighlightVillagerPacket(@Nullable UUID villagerId) {
        this.villagerId = villagerId;
    }

    public S2CHighlightVillagerPacket(FriendlyByteBuf buffer) {
        this.villagerId = buffer.readBoolean() ? buffer.readUUID() : null;
    }

    public void encode(FriendlyByteBuf buffer) {
        buffer.writeBoolean(this.villagerId != null);
        if (this.villagerId != null) {
            buffer.writeUUID(this.villagerId);
        }
    }

    public void handle() {
        DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
                () -> () -> ClientHighlightData.set(this.villagerId));
    }
}
