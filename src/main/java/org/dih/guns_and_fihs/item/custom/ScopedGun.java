package org.dih.guns_and_fihs.item.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

// A gun you can look through the scope of. The zooming and scope picture are in client/ScopeHandler.
public abstract class ScopedGun extends GunItem {
    public static final String SCOPE_KEY = "key.guns_and_fihs.scope";

    protected ScopedGun(Item.Properties properties) {
        super(properties);
    }

    // How many times closer things look through the scope
    public abstract float getScopeZoom();

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.guns_and_fihs.scope", Component.keybind(SCOPE_KEY))
                .withStyle(ChatFormatting.GRAY));
    }
}
