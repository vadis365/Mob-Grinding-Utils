package mob_grinding_utils.inventory.client;

import mob_grinding_utils.BlockEntities.BlockEntityMGUSpawner;
import mob_grinding_utils.inventory.server.ContainerMGUSpawner;
import mob_grinding_utils.network.BEGuiClick;
import mob_grinding_utils.util.RL;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import javax.annotation.Nonnull;

public class GuiMGUSpawner extends MGUScreen<ContainerMGUSpawner> {
    protected final ContainerMGUSpawner container;
    private final BlockEntityMGUSpawner tile;

    public GuiMGUSpawner(ContainerMGUSpawner container, Inventory playerInventory, Component name) {
        super(container, playerInventory, name, RL.mgu("textures/gui/entity_spawner_gui.png"), 176, 226);
        this.container = container;
        this.tile = this.container.tile;
    }

    @Override
    public void init() {
        super.init();
        clearWidgets();

        Button.OnPress message = button -> {
            if (button instanceof GuiMGUButton)
                ClientPacketDistributor.sendToServer(new BEGuiClick(tile.getBlockPos(), ((GuiMGUButton)button).id));
        };

        addRenderableWidget(new GuiMGUButton(leftPos + 101, topPos + 113, GuiMGUButton.Size.LARGE, 0, Component.empty(), (button) -> {
            ClientPacketDistributor.sendToServer(new BEGuiClick(tile.getBlockPos(), 0));
            tile.showRenderBox = !tile.showRenderBox;
        }));

        addRenderableWidget(new GuiMGUButton(leftPos + 101, topPos + 25, GuiMGUButton.Size.SMALL, 1, Component.literal("-"), message));
        addRenderableWidget(new GuiMGUButton(leftPos + 153, topPos + 25, GuiMGUButton.Size.SMALL, 2, Component.literal("+"), message));
        addRenderableWidget(new GuiMGUButton(leftPos + 101, topPos + 59, GuiMGUButton.Size.SMALL, 3, Component.literal("-"), message));
        addRenderableWidget(new GuiMGUButton(leftPos + 153, topPos + 59, GuiMGUButton.Size.SMALL, 4, Component.literal("+"), message));
        addRenderableWidget(new GuiMGUButton(leftPos + 101, topPos + 93, GuiMGUButton.Size.SMALL, 5, Component.literal("-"), message));
        addRenderableWidget(new GuiMGUButton(leftPos + 153, topPos + 93, GuiMGUButton.Size.SMALL, 6, Component.literal("+"), message));
    }

    @Override
    protected void extractLabels(@Nonnull GuiGraphicsExtractor gg, int mouseX, int mouseY) {
        gg.text(font, title, 8, imageHeight - 220, 0xFF404040, false);

        gg.text(font, Component.translatable("block.mob_grinding_utils.absorption_hopper_d_u"), 102, 14, 0xFF404040, false);

        gg.text(font, Component.translatable("block.mob_grinding_utils.absorption_hopper_n_s"), 102, 48, 0xFF404040, false);
        gg.text(font, Component.translatable("block.mob_grinding_utils.absorption_hopper_w_e"), 102, 82, 0xFF404040, false);

        drawCenteredString(gg, !tile.showRenderBox ? "Show Area" : "Hide Area", 135, 117, 0xFFE0E0E0, true);

        if(tile.getProgress() > 0)
            drawCenteredString(gg, "Attempting Spawn", 52, 98, 0xFF404040, false);

        drawCenteredString(gg, String.valueOf(tile.getOffsetY()), 135, 29, 0xFF50A7E1, false);//NS
        drawCenteredString(gg, String.valueOf(tile.getOffsetZ()), 135, 63, 0xFF50A7E1, false);//WE
        drawCenteredString(gg, String.valueOf(tile.getOffsetX()), 135, 97, 0xFF50A7E1, false);//DU
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor gg, int mouseX, int mouseY, float partialTicks) {
        super.extractBackground(gg, mouseX, mouseY, partialTicks);

        gg.blit(RenderPipelines.GUI_TEXTURED, TEX, leftPos + 44, topPos + 71 - tile.getProgressScaled(28), 178, 28 - tile.getProgressScaled(28), 16, 28, 256, 256);
    }

}