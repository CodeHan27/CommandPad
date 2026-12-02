package com.example.commandpad;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 大的指令編輯頁：一行一個指令，完成時用 "; " 合併存回 */
public class DetailScreen extends Screen {
    private final Screen parent;
    private final CommandStore.Entry entry;
    private final List<String> lines;
    private int page = 0;

    public DetailScreen(Screen parent, CommandStore.Entry entry) {
        super(Component.literal("編輯指令內容"));
        this.parent = parent;
        this.entry = entry;
        this.lines = new ArrayList<>(CommandStore.splitCommands(entry.command));
        if (this.lines.isEmpty()) this.lines.add("");
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int x0 = cx - 160;

        String shown = entry.name.isBlank() ? "(未命名)" : entry.name;
        this.addRenderableWidget(new StringWidget(cx - 150, 8, 300, 14,
                Component.literal(this.title.getString() + "：" + shown), this.font));
        this.addRenderableWidget(new StringWidget(cx - 150, 22, 300, 12,
                Component.literal("每行一個指令；寫 wait 數字 可額外等待 tick"), this.font));

        int pageSize = Math.max(3, (this.height - 110) / 24);
        int pages = Math.max(1, (lines.size() + pageSize - 1) / pageSize);
        page = Math.min(page, pages - 1);

        int from = page * pageSize;
        int to = Math.min(lines.size(), from + pageSize);
        int y = 38;
        for (int i = from; i < to; i++) {
            final int idx = i;

            EditBox box = new EditBox(this.font, x0, y, 250, 20, Component.literal("指令"));
            box.setMaxLength(500);
            box.setValue(lines.get(idx));
            box.setResponder(s -> lines.set(idx, s));
            this.addRenderableWidget(box);

            this.addRenderableWidget(Button.builder(Component.literal("↑"), b -> {
                Collections.swap(lines, idx, idx - 1);
                page = (idx - 1) / pageSize;
                this.rebuildWidgets();
            }).bounds(x0 + 254, y, 16, 20).build()).active = idx > 0;

            this.addRenderableWidget(Button.builder(Component.literal("↓"), b -> {
                Collections.swap(lines, idx, idx + 1);
                page = (idx + 1) / pageSize;
                this.rebuildWidgets();
            }).bounds(x0 + 272, y, 16, 20).build()).active = idx < lines.size() - 1;

            this.addRenderableWidget(Button.builder(Component.literal("X"), b -> {
                lines.remove(idx);
                if (lines.isEmpty()) lines.add("");
                this.rebuildWidgets();
            }).bounds(x0 + 292, y, 20, 20).build());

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

        this.addRenderableWidget(Button.builder(Component.literal("+ 新增一行"), b -> {
            lines.add("");
            page = Math.max(0, (lines.size() - 1) / pageSize);
            this.rebuildWidgets();
        }).bounds(cx - 100, this.height - 28, 98, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("完成"), b -> this.onClose())
                .bounds(cx + 2, this.height - 28, 98, 20).build());
    }

    @Override
    public void onClose() {
        List<String> clean = new ArrayList<>();
        for (String l : lines) {
            if (!l.isBlank()) clean.add(l.trim());
        }
        entry.command = String.join("; ", clean);
        this.minecraft.gui.setScreen(parent);
    }
}
