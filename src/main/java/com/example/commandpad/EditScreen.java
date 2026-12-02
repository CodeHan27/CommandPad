package com.example.commandpad;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Collections;
import java.util.List;

/** 頁面二：新增、修改、刪除、調整順序，並設定重複次數 */
public class EditScreen extends Screen {
    private final Screen parent;
    private int page = 0;

    public EditScreen(Screen parent) {
        super(Component.literal("編輯指令"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int x0 = cx - 175;
        List<CommandStore.Entry> list = CommandStore.entries();

        this.addRenderableWidget(new StringWidget(cx - 100, 8, 200, 14, this.title, this.font));
        this.addRenderableWidget(new StringWidget(x0, 24, 80, 12, Component.literal("名稱"), this.font));
        this.addRenderableWidget(new StringWidget(x0 + 84, 24, 168, 12, Component.literal("指令"), this.font));
        this.addRenderableWidget(new StringWidget(x0 + 256, 24, 32, 12, Component.literal("次數"), this.font));

        int pageSize = Math.max(3, (this.height - 110) / 24);
        int pages = Math.max(1, (list.size() + pageSize - 1) / pageSize);
        page = Math.min(page, pages - 1);

        int from = page * pageSize;
        int to = Math.min(list.size(), from + pageSize);
        int y = 38;
        for (int i = from; i < to; i++) {
            final int idx = i;
            CommandStore.Entry e = list.get(i);

            EditBox name = new EditBox(this.font, x0, y, 80, 20, Component.literal("名稱"));
            name.setMaxLength(32);
            name.setValue(e.name);
            name.setResponder(s -> e.name = s);
            this.addRenderableWidget(name);

            EditBox cmd = new EditBox(this.font, x0 + 84, y, 148, 20, Component.literal("指令"));
            cmd.setMaxLength(1000);
            cmd.setValue(e.command);
            cmd.setResponder(s -> e.command = s);
            this.addRenderableWidget(cmd);

            // 展開：開啟大的指令編輯頁
            this.addRenderableWidget(Button.builder(Component.literal("▼"),
                    b -> this.minecraft.gui.setScreen(new DetailScreen(this, e)))
                    .bounds(x0 + 234, y, 18, 20).build());

            EditBox rep = new EditBox(this.font, x0 + 256, y, 32, 20, Component.literal("次數"));
            rep.setMaxLength(3);
            rep.setValue(String.valueOf(e.repeat));
            rep.setResponder(s -> {
                try {
                    e.repeat = Math.max(1, Integer.parseInt(s.trim()));
                } catch (NumberFormatException ex) {
                    e.repeat = 1;
                }
            });
            this.addRenderableWidget(rep);

            // 往上移
            this.addRenderableWidget(Button.builder(Component.literal("↑"), b -> {
                Collections.swap(list, idx, idx - 1);
                page = (idx - 1) / pageSize;
                this.rebuildWidgets();
            }).bounds(x0 + 292, y, 16, 20).build()).active = idx > 0;

            // 往下移
            this.addRenderableWidget(Button.builder(Component.literal("↓"), b -> {
                Collections.swap(list, idx, idx + 1);
                page = (idx + 1) / pageSize;
                this.rebuildWidgets();
            }).bounds(x0 + 310, y, 16, 20).build()).active = idx < list.size() - 1;

            // 刪除
            this.addRenderableWidget(Button.builder(Component.literal("X"), b -> {
                list.remove(e);
                this.rebuildWidgets();
            }).bounds(x0 + 330, y, 20, 20).build());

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

        this.addRenderableWidget(Button.builder(Component.literal("+ 新增"), b -> {
            list.add(new CommandStore.Entry("", ""));
            page = Math.max(0, (list.size() - 1) / pageSize);
            this.rebuildWidgets();
        }).bounds(cx - 100, this.height - 28, 98, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("完成"), b -> this.onClose())
                .bounds(cx + 2, this.height - 28, 98, 20).build());
    }

    @Override
    public void removed() {
        CommandStore.save();
    }

    @Override
    public void onClose() {
        CommandStore.save();
        this.minecraft.gui.setScreen(parent);
    }
}
