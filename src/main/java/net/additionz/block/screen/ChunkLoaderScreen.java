package net.additionz.block.screen;

import com.mojang.blaze3d.systems.RenderSystem;

import net.additionz.AdditionMain;
import net.additionz.network.packet.ChunkLoaderPacket;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public class ChunkLoaderScreen extends AbstractContainerScreen<ChunkLoaderScreenHandler> implements ContainerListener {

    private static final ResourceLocation TEXTURE = ResourceLocation.parse("additionz:textures/gui/chunk_loader.png");
    private final ChunkLoaderScreen.ChunkButton[] chunkButtons = new ChunkLoaderScreen.ChunkButton[9];

    public ChunkLoaderScreen(ChunkLoaderScreenHandler handler, Inventory inventory, Component title) {
        super(handler, inventory, title);
    }

    @Override
    protected void init() {
        super.init();
        this.menu.addSlotListener(this);

        int k = 0;
        int o = 0;
        for (int l = 0; l < 9; ++l) {
            if (l != 0 && l % 3 == 0) {
                k = 0;
                o += 18;
            }
            final int chunkId = l;
            this.chunkButtons[l] = this.addRenderableWidget(new ChunkLoaderScreen.ChunkButton(this.leftPos + 16 + k, this.topPos + 16 + o, (button) -> {
                if (button instanceof ChunkButton chunkButton) {
                    if (chunkButton.enabled) {
                        if (chunkId != 4) {
                            ClientPlayNetworking.send(new ChunkLoaderPacket(this.menu.getChunkLoaderEntity().getBlockPos(), chunkId, false));
                            this.menu.getChunkLoaderEntity().removeChunk(chunkId);
                        }
                    } else if (chunkButton.canActivate) {
                        if (this.menu.getChunkLoaderEntity().getChunkList().size() < this.menu.getChunkLoaderEntity().getMaxChunksLoaded()) {
                            ClientPlayNetworking.send(new ChunkLoaderPacket(this.menu.getChunkLoaderEntity().getBlockPos(), chunkId, true));
                            this.menu.getChunkLoaderEntity().addChunk(chunkId);
                        }
                    }
                }
            }));
            if (this.menu.getExistingForcedChunkIds().contains(l)) {
                this.chunkButtons[l].loadedByOtherChunkLoader = true;
            }
            k += 18;
        }
    }

    @Override
    public void containerTick() {
        super.containerTick();
        for (int l = 0; l < 9; l++) {
            if (this.chunkButtons[l].loadedByOtherChunkLoader) {
                continue;
            }
            if (this.menu.getChunkLoaderEntity().getBurnTime() > 0) {
                if (this.menu.getChunkLoaderEntity().getChunkList().contains(l)) {
                    if (!this.chunkButtons[l].canActivate || !this.chunkButtons[l].enabled) {
                        this.chunkButtons[l].canActivate = true;
                        this.chunkButtons[l].enabled = true;
                    }
                } else if (this.menu.getChunkLoaderEntity().getMaxChunksLoaded() != 1
                        && this.menu.getChunkLoaderEntity().getChunkList().size() < this.menu.getChunkLoaderEntity().getMaxChunksLoaded()) {
                    if (!this.chunkButtons[l].canActivate) {
                        this.chunkButtons[l].canActivate = true;
                    }
                    this.chunkButtons[l].enabled = false;
                } else if (this.chunkButtons[l].canActivate || this.chunkButtons[l].enabled) {
                    this.chunkButtons[l].canActivate = false;
                    this.chunkButtons[l].enabled = false;
                }
            } else if (!this.menu.getChunkLoaderEntity().isActive() && this.chunkButtons[l].canActivate) {
                this.chunkButtons[l].canActivate = false;
            }
        }
    }

    @Override
    public void removed() {
        super.removed();
        this.menu.removeSlotListener(this);
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        if (this.menu.getChunkLoaderEntity().getBurnTime() > 0) {
            float remainingBurn = (float) this.menu.getChunkLoaderEntity().getBurnTime() / (float) AdditionMain.CONFIG.chunk_loader_fuel_time;
            context.blit(TEXTURE, this.leftPos + 118, this.topPos + 9 + 20 - (int) (remainingBurn * 20.0f), 176, 20 - (int) (remainingBurn * 20.0f), 12, (int) (remainingBurn * 20.0f));
        }

        this.renderTooltip(context, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics context, float delta, int mouseX, int mouseY) {
        context.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics context, int mouseX, int mouseY) {
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void slotChanged(AbstractContainerMenu var1, int var2, ItemStack var3) {
    }

    @Override
    public void dataChanged(AbstractContainerMenu var1, int var2, int var3) {
    }

    public class ChunkButton extends Button {

        private boolean enabled = false;
        private boolean canActivate = false;
        private boolean loadedByOtherChunkLoader = false;

        public ChunkButton(int x, int y, Button.OnPress onPress) {
            super(x, y, 18, 18, Component.nullToEmpty(""), onPress, DEFAULT_NARRATION);
        }

        @Override
        protected void renderWidget(GuiGraphics context, int mouseX, int mouseY, float delta) {
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, this.alpha);
            int i = this.getTextureY();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.enableDepthTest();
            context.blit(TEXTURE, this.getX(), this.getY(), i * 18, 166, this.width, this.height);
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (!this.canActivate || this.loadedByOtherChunkLoader) {
                return false;
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }

        private int getTextureY() {
            int i = 0;
            if (this.loadedByOtherChunkLoader) {
                return 4;
            } else if (!this.canActivate) {
                return 3;
            } else if (this.enabled) {
                i = 1;
            } else if (this.isHovered()) {
                i = 2;
            }
            return i;
        }

    }

}
