package com.feiyu.eepowerbridge.client;

import com.feiyu.eepowerbridge.menu.PowerBridgeMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** 电力转化机界面：一个停止按钮 + 一个方向按钮 + 状态。 */
public class PowerBridgeScreen extends AbstractContainerScreen<PowerBridgeMenu> {

    private Button runButton;
    private Button modeButton;

    public PowerBridgeScreen(PowerBridgeMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 200;
        this.imageHeight = 116;
    }

    private int data(int i) {
        var d = menu.data();
        return i >= 0 && i < d.getCount() ? d.get(i) : 0;
    }

    @Override
    protected void init() {
        super.init();
        int x = leftPos + 8;
        int y = topPos + 8;
        runButton = addRenderableWidget(Button.builder(Component.empty(),
                b -> click(PowerBridgeMenu.BUTTON_TOGGLE_RUNNING)).bounds(x, y, 184, 20).build());
        modeButton = addRenderableWidget(Button.builder(Component.empty(),
                b -> click(PowerBridgeMenu.BUTTON_TOGGLE_MODE)).bounds(x, y + 24, 184, 20).build());
    }

    private void click(int id) {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xE8101010);
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + 1, 0xFF3B2E12);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);

        boolean running = data(0) == 1;
        boolean source = data(1) == 1;
        int stored = data(2);
        int voltage = data(3);
        int measured = data(4);
        int capacity = data(5);

        if (runButton != null) {
            runButton.setMessage(Component.literal(running ? "■ 停止转换" : "▶ 开始转换"));
        }
        if (modeButton != null) {
            modeButton.setMessage(Component.literal(source ? "输出方式：FE → EE（点此切换）"
                    : "输出方式：EE → FE（点此切换）"));
        }

        super.render(graphics, mouseX, mouseY, partialTick);

        int x = leftPos + 10;
        int y = topPos + 54;
        graphics.drawString(font, Component.literal("运行：" + (running ? "运行中" : "已停止")),
                x, y, running ? 0x9BE28F : 0xFFB060, false);
        graphics.drawString(font, Component.literal("电压：" + voltage + " V   实测：" + measured + " V"),
                x, y + 14, 0x8FE9FF, false);
        graphics.drawString(font, Component.literal(String.format("缓冲：%,d / %,d FE", stored, capacity)),
                x, y + 28, 0x9BE28F, false);
        graphics.drawString(font, Component.literal(source ? "FE → EE：向电网馈电" : "EE → FE：从电网取电"),
                x, y + 42, 0xBBBBBB, false);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, this.title, 8, -12, 0xFFFFFF, false);
    }
}
