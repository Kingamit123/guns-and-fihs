package org.dih.guns_and_fihs.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleMenuProvider;
import org.dih.guns_and_fihs.inventory.GunForgeMenu;

public class GunForgeBlock  extends Block {
    public GunForgeBlock(BlockBehaviour.Properties properties) {
        super(properties);

    }


// Make sure your other imports for InteractionResult, Level, BlockPos, Player, etc. are still there!

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide) {
            // This opens the UI and assigns it a title that you can translate in your en_us.json
            player.openMenu(new SimpleMenuProvider(
                    (containerId, playerInventory, playerEntity) -> new GunForgeMenu(containerId, playerInventory),
                    Component.translatable("screen.guns_and_fihs.gun_forge")
            ));
        }

        return InteractionResult.sidedSuccess(level.isClientSide());
    }
    }

