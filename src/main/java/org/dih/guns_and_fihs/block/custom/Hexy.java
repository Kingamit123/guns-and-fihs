package org.dih.guns_and_fihs.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import org.dih.guns_and_fihs.block.ModBlocks;
import org.dih.guns_and_fihs.item.ModItem;

public class Hexy extends Block {
    public Hexy(Properties properties) {
        super(properties);

    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {

        level.playSound(player, pos, SoundEvents.AMETHYST_CLUSTER_PLACE, SoundSource.BLOCKS, 1f ,1f);
return InteractionResult.SUCCESS;
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
     if (entity instanceof ItemEntity itemEntity) {
         if (itemEntity.getItem().getItem() == ModItem.REALGUN.get()) {
             itemEntity.setItem(new ItemStack(ModBlocks.HOWITFEELSCOOKINGYAMMYFOODASABOYBLOCK.get(),itemEntity.getItem().getCount()));
         }
     }

     super.stepOn(level,pos, state ,entity );

    }

}



