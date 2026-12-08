package com.example.pickablezombies;

import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class ZombieItem extends Item {
    public ZombieItem(Item.Properties properties) {
        super(properties);
    }

    /** Right-click a block to release the zombie on top of / next to it. */
    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.SUCCESS;
        }
        ItemStack stack = ctx.getItemInHand();
        var pos = ctx.getClickedPos().relative(ctx.getClickedFace());

        if (ZombieStorage.release(stack, serverLevel, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5)) {
            stack.consume(1, ctx.getPlayer());
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.FAIL;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
                                Consumer<Component> consumer, TooltipFlag flag) {
        consumer.accept(Component.translatable("tooltip.pickablezombies.hint").withStyle(ChatFormatting.GRAY));
    }
}
