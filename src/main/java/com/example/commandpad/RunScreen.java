package com.example.commandpad;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/** 頁面一：選擇要執行的指令 */
public class RunScreen extends Screen {
    private final Screen parent;
    private int page = 0;

    public RunScreen(Screen parent) {
        super(Component.literal("指令面板"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        List<CommandStore.Entry> list = CommandStore.entries();

        this.addRenderableWidget(new StringWidget(cx - 100, 12, 200, 14, this.title, this.font));

        int pageSize = Math.max(3, (this.height - 100) / 24);
        int pages = Math.max(1, (list.size() + pageSize - 1) / pageSize);
        page = Math.min(page, pages - 1);

        if (list.isEmpty()) {
            this.addRenderableWidget(new StringWidget(cx - 150, 50, 300, 14,
                    Component.literal("還沒有指令，請按「編輯指令」新增"), this.font));
        }

        int from = page * pageSize;
        int to = Math.min(list.size(), from + pageSize);
        int y = 36;
        for (int i = from; i < to; i++) {
            CommandStore.Entry e = list.get(i);
            String label = e.name.isBlank() ? e.command : e.name;
            if (e.repeat > 1) label += "  ×" + e.repeat;
            this.addRenderableWidget(Button.builder(Component.literal(label), b -> {
                CommandStore.run(this.minecraft, e.command, e.repeat);
                this.onClose();
            }).bounds(cx - 100, y, 200, 20).build());
            y += 24;
        }

        int by = this.height - 52;
        this.addRenderableWidget(Button.builder(Component.literal("<"), b -> {
            page = Math.max(0, page - 1);
            this.rebuildWidgets();
        }).bounds(cx - 100, by, 40, 20).build()).active = page > 0;

        this.addRenderableWidget(new StringWidget(cx - 55, by + 5, 110, 12,
                Component.literal((page + 1) + " / " + pages), this.font));

        this.addRenderableWidget(Button.builder(Component.literal(">"), b -> {
            page = Math.min(pages - 1, page + 1);
            this.rebuildWidgets();
        }).bounds(cx + 60, by, 40, 20).build()).active = page < pages - 1;

        this.addRenderableWidget(Button.builder(Component.literal("編輯"),
                b -> this.minecraft.gui.setScreen(new EditScreen(this)))
                .bounds(cx - 100, this.height - 28, 64, 20).build());

        int running = CommandStore.runningCount();
        this.addRenderableWidget(Button.builder(Component.literal("停止 (" + running + ")"), b -> {
            CommandStore.cancelAll();
            this.rebuildWidgets();
        }).bounds(cx - 32, this.height - 28, 64, 20).build()).active = running > 0;

        this.addRenderableWidget(Button.builder(Component.literal("關閉"), b -> this.onClose())
                .bounds(cx + 36, this.height - 28, 64, 20).build());
    }

    @Override
    public void onClose() {
        this.minecraft.gui.setScreen(parent);
    }
}
