package org.dih.guns_and_fihs.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.dih.guns_and_fihs.inventory.GunForgeMenu;
import org.dih.guns_and_fihs.item.custom.GunItem;
import org.dih.guns_and_fihs.secret.SecretCode;

@EventBusSubscriber(modid = "guns_and_fihs", bus = EventBusSubscriber.Bus.MOD)
public class ModNetworking {

    // Sent when the player presses Forge, with the recipe they picked
    public record ForgeGunPayload(ResourceLocation recipeId) implements CustomPacketPayload {
        public static final Type<ForgeGunPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("guns_and_fihs", "forge_gun"));
        public static final StreamCodec<ByteBuf, ForgeGunPayload> STREAM_CODEC =
                ResourceLocation.STREAM_CODEC.map(ForgeGunPayload::new, ForgeGunPayload::recipeId);

        @Override
        public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }


    // Sent when the player presses the reload key
    public record ReloadPayload() implements CustomPacketPayload {
        public static final Type<ReloadPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("guns_and_fihs", "reload"));
        public static final StreamCodec<ByteBuf, ReloadPayload> STREAM_CODEC = StreamCodec.unit(new ReloadPayload());

        @Override
        public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    // Sent when the player types something in the hidden code box
    public record SecretCodePayload(String code) implements CustomPacketPayload {
        public static final Type<SecretCodePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("guns_and_fihs", "secret_code"));
        public static final StreamCodec<ByteBuf, SecretCodePayload> STREAM_CODEC =
                ByteBufCodecs.stringUtf8(SecretCode.MAX_LENGTH).map(SecretCodePayload::new, SecretCodePayload::code);

        @Override
        public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    // Tells a player's game if the secret recipes are unlocked
    public record SecretStatusPayload(boolean unlocked) implements CustomPacketPayload {
        public static final Type<SecretStatusPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("guns_and_fihs", "secret_status"));
        public static final StreamCodec<ByteBuf, SecretStatusPayload> STREAM_CODEC =
                ByteBufCodecs.BOOL.map(SecretStatusPayload::new, SecretStatusPayload::unlocked);

        @Override
        public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }


    @SubscribeEvent
    public static void register(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("4");
        registrar.playToServer(
                ForgeGunPayload.TYPE,
                ForgeGunPayload.STREAM_CODEC,
                ModNetworking::handleForgeClick
        );
        registrar.playToServer(
                SecretCodePayload.TYPE,
                SecretCodePayload.STREAM_CODEC,
                ModNetworking::handleSecretCode
        );
        registrar.playToServer(
                ReloadPayload.TYPE,
                ReloadPayload.STREAM_CODEC,
                ModNetworking::handleReload
        );
        registrar.playToClient(
                SecretStatusPayload.TYPE,
                SecretStatusPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> SecretCode.setClientUnlocked(payload.unlocked()))
        );
    }


    public static void handleReload(final ReloadPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            ItemStack held = context.player().getMainHandItem();
            if (!context.player().isSpectator() && held.getItem() instanceof GunItem gun) {
                gun.startReload(context.player().level(), context.player(), held);
            }
        });
    }


    public static void sendSecretStatus(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new SecretStatusPayload(SecretCode.isUnlocked(player)));
    }


    public static void handleSecretCode(final SecretCodePayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player
                    && player.containerMenu instanceof GunForgeMenu menu
                    && menu.stillValid(player)) {
                menu.tryCode(player, payload.code());
            }
        });
    }


    public static void handleForgeClick(final ForgeGunPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player
                    && player.containerMenu instanceof GunForgeMenu menu
                    && menu.stillValid(player)) {
                menu.forge(player, payload.recipeId());
            }
        });
    }
}
