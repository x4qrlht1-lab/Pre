package com.autoswitch;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

public class AutoSwitchClient implements ClientModInitializer {

    public static boolean enabled = false;

    @Override
    public void onInitializeClient() {

        // Komutlar
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("deneme")
                    .executes(context -> {
                        enabled = true;
                        MinecraftClient.getInstance().player.sendMessage(
                                Text.literal("§a[AutoSwitch] Açıldı!"), false);
                        return 1;
                    }));

            dispatcher.register(ClientCommandManager.literal("deneyelim")
                    .executes(context -> {
                        enabled = false;
                        MinecraftClient.getInstance().player.sendMessage(
                                Text.literal("§c[AutoSwitch] Kapatıldı!"), false);
                        return 1;
                    }));
        });

        // Her tick kontrol
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!enabled || client.player == null || client.world == null) return;

            HitResult hit = client.crosshairTarget;
            boolean lookingAtPlayer = false;

            if (hit != null && hit.getType() == HitResult.Type.ENTITY) {
                EntityHitResult entityHit = (EntityHitResult) hit;
                Entity target = entityHit.getEntity();
                if (target instanceof PlayerEntity && target != client.player) {
                    lookingAtPlayer = true;
                }
            }

            if (lookingAtPlayer) {
                // Kılıç (Netherite > Diamond > Iron...)
                switchToItem(client,
                        Items.NETHERITE_SWORD,
                        Items.DIAMOND_SWORD,
                        Items.IRON_SWORD,
                        Items.GOLDEN_SWORD,
                        Items.STONE_SWORD,
                        Items.WOODEN_SWORD
                );
            } else {
                // Fişek
                switchToItem(client, Items.FIREWORK_ROCKET);
            }
        });
    }

    private void switchToItem(MinecraftClient client, net.minecraft.item.Item... items) {
        ItemStack current = client.player.getMainHandStack();

        // Zaten doğru item elindeyse dokunma
        for (net.minecraft.item.Item item : items) {
            if (current.isOf(item)) return;
        }

        // Hotbar'da ara
        for (int i = 0; i < 9; i++) {
            ItemStack stack = client.player.getInventory().getStack(i);
            for (net.minecraft.item.Item item : items) {
                if (stack.isOf(item)) {
                    client.player.getInventory().selectedSlot = i;
                    return;
                }
            }
        }
    }
}
