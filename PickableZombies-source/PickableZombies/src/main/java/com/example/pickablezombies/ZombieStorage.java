package com.example.pickablezombies;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;

/** Saves a zombie's full state (health, armor, name, baby, effects...) into an item, and restores it. */
public final class ZombieStorage {
    private ZombieStorage() {}

    public static ItemStack pack(Entity zombie, ServerLevel level, Item item) {
        TagValueOutput out = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level.registryAccess());
        zombie.saveWithoutId(out);
        CompoundTag tag = out.buildResult();
        tag.remove("UUID");       // the released zombie gets a fresh UUID
        tag.remove("Passengers");

        ItemStack stack = new ItemStack(item);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return stack;
    }

    public static boolean hasZombie(ItemStack stack) {
        return stack.get(DataComponents.CUSTOM_DATA) != null;
    }

    /** Spawns the stored zombie at the given position. Returns false if the item has no data or spawning failed. */
    public static boolean release(ItemStack stack, ServerLevel level, double x, double y, double z) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return false;

        Entity zombie = EntityType.ZOMBIE.create(level, EntitySpawnReason.SPAWN_ITEM_USE);
        if (zombie == null) return false;

        zombie.load(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), data.copyTag()));
        zombie.setPos(x, y, z);
        if (zombie instanceof Mob mob) {
            mob.setPersistenceRequired(); // don't let a released zombie despawn
        }
        return level.addFreshEntity(zombie);
    }
}
