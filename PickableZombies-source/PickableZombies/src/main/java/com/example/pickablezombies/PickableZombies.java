package com.example.pickablezombies;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class PickableZombies implements ModInitializer {
    public static final String MOD_ID = "pickablezombies";

    public static Item ZOMBIE_ITEM;

    @Override
    public void onInitialize() {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, "zombie"));
        ZOMBIE_ITEM = Registry.register(BuiltInRegistries.ITEM, key,
                new ZombieItem(new Item.Properties().setId(key).stacksTo(1)));

        // Sneak + right-click a zombie (main hand) to pick it up.
        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
            if (!player.isShiftKeyDown()) return InteractionResult.PASS;
            if (player.isSpectator()) return InteractionResult.PASS;
            // Exact match: plain zombies only (not husks, drowned or zombie villagers).
            if (entity.getType() != EntityType.ZOMBIE) return InteractionResult.PASS;
            if (!(entity instanceof LivingEntity living) || !living.isAlive()) return InteractionResult.PASS;

            if (!(level instanceof ServerLevel serverLevel)) {
                return InteractionResult.SUCCESS; // client: just swing the arm
            }

            ItemStack stack = ZombieStorage.pack(living, serverLevel, ZOMBIE_ITEM);
            entity.discard();
            if (!player.getInventory().add(stack)) {
                player.drop(stack, false);
            }
            return InteractionResult.SUCCESS;
        });
    }
}
