package org.dih.guns_and_fihs.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.network.PacketDistributor;
import org.dih.guns_and_fihs.inventory.GunForgeMenu;
import org.dih.guns_and_fihs.network.ModNetworking;
import org.dih.guns_and_fihs.recipe.GunForgeRecipe;
import org.dih.guns_and_fihs.secret.SecretCode;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

// Left: every gun you can forge. Right: the picked gun, what it costs and the Forge button.
public class GunForgeScreen extends AbstractContainerScreen<GunForgeMenu> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("guns_and_fihs", "textures/gui/gun_forge_panel.png");

    private static final int COLUMNS = 2;
    private static final int ROWS = 5;
    private static final int GRID_X = 8;
    private static final int GRID_Y = 18;

    private static final int PREVIEW_X = 54;
    private static final int PREVIEW_Y = 35;
    private static final int PREVIEW_SCALE = 3;

    private static final int INGREDIENTS_X = 110;
    private static final int INGREDIENTS_Y = 33;
    private static final int INGREDIENTS_HEIGHT = 74;
    private static final int INGREDIENT_ROW = 18;

    private static final int WHITE = 0xFFFFFF;
    private static final int GREEN = 0x6BE36B;
    private static final int RED = 0xFF6B6B;

    // Clicking the bottom right screw opens the hidden code box
    private static final int SCREW_X = 166;
    private static final int SCREW_Y = 198;
    private static final int SCREW_SIZE = 7;

    private List<RecipeHolder<GunForgeRecipe>> recipes;
    private final List<RecipeButton> recipeButtons = new ArrayList<>();
    private RecipeHolder<GunForgeRecipe> selected;
    private Button forgeButton;
    private EditBox codeBox;
    private int scrollRow = 0;

    public GunForgeScreen(GunForgeMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageHeight = 206;
        this.inventoryLabelY = 113;
        this.recipes = findVisibleRecipes(playerInventory.player);
        this.selected = recipes.isEmpty() ? null : recipes.getFirst();
    }

    private static List<RecipeHolder<GunForgeRecipe>> findVisibleRecipes(Player player) {
        return GunForgeRecipe.getAll(player.level()).stream()
                .filter(holder -> holder.value().isVisibleTo(player))
                .toList();
    }

    @Override
    protected void init() {
        super.init();
        forgeButton = addRenderableWidget(Button.builder(Component.translatable("screen.guns_and_fihs.gun_forge.forge"), button -> forge())
                .bounds(leftPos + PREVIEW_X - 1, topPos + 88, 50, 18)
                .tooltip(Tooltip.create(Component.translatable("screen.guns_and_fihs.gun_forge.forge.tooltip")))
                .build());
        codeBox = addRenderableWidget(createCodeBox());
        addRecipeButtons();
        updateForgeButton();
    }

    private EditBox createCodeBox() {
        EditBox box = new EditBox(font, leftPos + 78, topPos + 110, 90, 12, Component.empty());
        box.setMaxLength(SecretCode.MAX_LENGTH);
        // Show stars so nobody watching can read the code
        box.setFormatter((text, position) -> FormattedCharSequence.forward("*".repeat(text.length()), Style.EMPTY));
        box.setVisible(false);
        return box;
    }

    private void toggleCodeBox() {
        codeBox.setValue("");
        codeBox.setVisible(!codeBox.isVisible());
        setFocused(codeBox.isVisible() ? codeBox : null);
    }

    private void submitCode() {
        PacketDistributor.sendToServer(new ModNetworking.SecretCodePayload(codeBox.getValue()));
        toggleCodeBox();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isHovering(SCREW_X, SCREW_Y, SCREW_SIZE, SCREW_SIZE, mouseX, mouseY)) {
            toggleCodeBox();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    // While typing the code, letters must not close the screen or move items
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!codeBox.canConsumeInput()) {
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
        switch (keyCode) {
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> submitCode();
            case GLFW.GLFW_KEY_ESCAPE -> toggleCodeBox();
            default -> codeBox.keyPressed(keyCode, scanCode, modifiers);
        }
        return true;
    }

    // Entering the code changes which guns are visible
    private void updateRecipes() {
        List<RecipeHolder<GunForgeRecipe>> visible = findVisibleRecipes(minecraft.player);
        if (visible.equals(recipes)) {
            return;
        }
        recipes = visible;
        scrollRow = 0;
        if (!recipes.contains(selected)) {
            selected = recipes.isEmpty() ? null : recipes.getFirst();
        }
        addRecipeButtons();
    }

    private void addRecipeButtons() {
        recipeButtons.forEach(this::removeWidget);
        recipeButtons.clear();
        int first = scrollRow * COLUMNS;
        int last = Math.min(recipes.size(), first + COLUMNS * ROWS);
        for (int i = first; i < last; i++) {
            int x = leftPos + GRID_X + (i - first) % COLUMNS * RecipeButton.SIZE;
            int y = topPos + GRID_Y + (i - first) / COLUMNS * RecipeButton.SIZE;
            recipeButtons.add(addRenderableWidget(new RecipeButton(x, y, recipes.get(i))));
        }
    }

    private void forge() {
        if (selected != null) {
            PacketDistributor.sendToServer(new ModNetworking.ForgeGunPayload(selected.id()));
        }
    }

    // The inventory can change at any time, so keep checking if the gun can be made
    @Override
    protected void containerTick() {
        updateRecipes();
        updateForgeButton();
    }

    private void updateForgeButton() {
        forgeButton.active = selected != null && selected.value().canCraft(minecraft.player);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int totalRows = (recipes.size() + COLUMNS - 1) / COLUMNS;
        int lastRow = Math.max(0, totalRows - ROWS);
        int newRow = Math.clamp(scrollRow - (int) Math.signum(scrollY), 0, lastRow);
        if (newRow != scrollRow) {
            scrollRow = newRow;
            addRecipeButtons();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        if (selected != null) {
            renderIngredientTooltip(guiGraphics, mouseX, mouseY);
        }
        this.renderTooltip(guiGraphics, mouseX, mouseY); // Renders item names when hovering
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, title, titleLabelX, 5, WHITE);
        guiGraphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, WHITE);
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        guiGraphics.blit(TEXTURE, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        if (selected != null) {
            GunForgeRecipe recipe = selected.value();
            renderPreview(guiGraphics, recipe.output());
            renderIngredients(guiGraphics, recipe.inputs());
        }
    }

    private void renderPreview(GuiGraphics guiGraphics, ItemStack gun) {
        guiGraphics.drawString(font, gun.getHoverName(), leftPos + PREVIEW_X, topPos + 21, WHITE);
        guiGraphics.pose().pushPose();
        // Pushed back so the big 3D gun never covers tooltips
        guiGraphics.pose().translate(leftPos + PREVIEW_X, topPos + PREVIEW_Y, -300);
        guiGraphics.pose().scale(PREVIEW_SCALE, PREVIEW_SCALE, PREVIEW_SCALE);
        guiGraphics.renderFakeItem(gun, 0, 0);
        guiGraphics.pose().popPose();
    }

    private void renderIngredients(GuiGraphics guiGraphics, List<ItemStack> ingredients) {
        for (int i = 0; i < ingredients.size(); i++) {
            ItemStack ingredient = ingredients.get(i);
            int x = leftPos + INGREDIENTS_X;
            int y = topPos + ingredientY(i);
            String amount = GunForgeRecipe.countOwned(minecraft.player, ingredient) + "/" + ingredient.getCount();
            boolean enough = GunForgeRecipe.hasEnough(minecraft.player, ingredient);
            guiGraphics.renderFakeItem(ingredient, x, y);
            guiGraphics.drawString(font, amount, x + 19, y + 5, enough ? GREEN : RED);
        }
    }

    // Rows move closer together when a recipe has too many ingredients to fit
    private int ingredientY(int index) {
        int rowHeight = Math.min(INGREDIENT_ROW, INGREDIENTS_HEIGHT / selected.value().inputs().size());
        return INGREDIENTS_Y + index * rowHeight;
    }

    private void renderIngredientTooltip(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        List<ItemStack> ingredients = selected.value().inputs();
        for (int i = 0; i < ingredients.size(); i++) {
            if (isHovering(INGREDIENTS_X, ingredientY(i), 16, 16, mouseX, mouseY)) {
                guiGraphics.renderTooltip(font, ingredients.get(i), mouseX, mouseY);
                return;
            }
        }
    }

    // One gun in the list on the left
    private class RecipeButton extends Button {
        private static final int SIZE = 18;
        private static final int SELECTED_COLOR = 0xFFFFA030;
        private static final int CRAFTABLE_COLOR = 0xFF4CAF50;
        private static final int HOVER_COLOR = 0x50FFFFFF;

        private final RecipeHolder<GunForgeRecipe> recipe;

        private RecipeButton(int x, int y, RecipeHolder<GunForgeRecipe> recipe) {
            super(x, y, SIZE, SIZE, recipe.value().output().getHoverName(), button -> {
                selected = recipe;
                updateForgeButton();
            }, DEFAULT_NARRATION);
            this.recipe = recipe;
            setTooltip(Tooltip.create(getMessage()));
        }

        @Override
        protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            if (isHoveredOrFocused()) {
                guiGraphics.fill(getX() + 1, getY() + 1, getX() + SIZE - 1, getY() + SIZE - 1, HOVER_COLOR);
            }
            guiGraphics.renderFakeItem(recipe.value().output(), getX() + 1, getY() + 1);
            if (recipe == selected) {
                guiGraphics.renderOutline(getX(), getY(), SIZE, SIZE, SELECTED_COLOR);
            } else if (recipe.value().canCraft(minecraft.player)) {
                guiGraphics.renderOutline(getX(), getY(), SIZE, SIZE, CRAFTABLE_COLOR);
            }
        }
    }
}
