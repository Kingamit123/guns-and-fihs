package org.dih.guns_and_fihs.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;

import java.util.List;

public class howitfeelscookingyammyfoodasaboyblock extends Block {
    public howitfeelscookingyammyfoodasaboyblock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(BlockStateProperties.OCCUPIED,false)
                .setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));

    }



    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {

        builder.add(BlockStateProperties.OCCUPIED, BlockStateProperties.HORIZONTAL_FACING);
    }
    @Override
    public boolean isBed(BlockState state, BlockGetter level, BlockPos pos, LivingEntity sleeper) {
        return true;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {

        if (level.isNight()) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal(player.getName().getString() + " is mommy's good boy"));
            player.heal(200000.0f);

            if (!level.isClientSide && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {

                serverPlayer.startSleepInBed(pos).left().ifPresent(problem -> {
                    System.out.println("SLEEP FAILED REASON: " + problem.name());




                });

            }

        } else {
            player.sendSystemMessage(net.minecraft.network.chat.Component.literal( player.getName().getString() + " Geva  is a femboys and femboys only come out at night "));

        }
        return InteractionResult.sidedSuccess(level.isClientSide);  }

    @Override
    public net.minecraft.core.Direction getBedDirection(BlockState state, net.minecraft.world.level.LevelReader level, BlockPos pos) {



        return net.minecraft.core.Direction.UP;
    }

    @Override
    public void appendHoverText(ItemStack  stack, Item.TooltipContext context, List<Component> tooltipC, TooltipFlag tooltipFla ) {

    tooltipC.add(Component.translatable("tooltip.guns_and_fihs.howitfeelscookingyammyfoodasaboyblock.tooltip"));

        super.appendHoverText(stack,context,tooltipC,tooltipFla);
    }
}