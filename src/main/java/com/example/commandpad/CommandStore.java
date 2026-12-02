package com.example.commandpad;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** 指令清單（存成 config/commandpad.json）與指令佇列 */
public final class CommandStore {
    public static final class Entry {
        public String name = "";
        public String command = "";
        public int repeat = 1;

        public Entry(String name, String command) {
            this.name = name;
            this.command = command;
            this.repeat = 1;
        }
    }

    /** 每條指令之間預設等待的 tick 數（20 tick = 1 秒） */
    public static final int DEFAULT_DELAY = 10;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("commandpad.json");

    private static List<Entry> entries = new ArrayList<>();
    /** 一個正在執行中的任務：自己的指令佇列與自己的等待計時 */
    private static final class Task {
        final ArrayDeque<String> queue = new ArrayDeque<>();
        int cooldown = 0;
    }

    /** 同時執行中的所有任務 */
    private static final List<Task> tasks = new ArrayList<>();

    private CommandStore() {}

    public static List<Entry> entries() {
        return entries;
    }

    public static void load() {
        if (!Files.exists(FILE)) {
            save(); // 第一次啟動：建立空清單
            return;
        }
        try (Reader r = Files.newBufferedReader(FILE)) {
            Entry[] arr = GSON.fromJson(r, Entry[].class);
            entries = new ArrayList<>();
            if (arr != null) {
                for (Entry e : Arrays.asList(arr)) {
                    if (e.name == null) e.name = "";
                    if (e.command == null) e.command = "";
                    if (e.repeat < 1) e.repeat = 1; // 舊檔案沒有這個欄位
                    entries.add(e);
                }
            }
        } catch (Exception e) {
            System.err.println("[CommandPad] 讀取設定失敗: " + e);
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(entries));
        } catch (IOException e) {
            System.err.println("[CommandPad] 儲存設定失敗: " + e);
        }
    }

    /**
     * 把指令排進佇列，整組重複 repeat 次。
     * 用 ; 分隔多條指令；寫 "wait 數字" 可額外等待那麼多 tick。
     * 方括號、大括號裡的 ; 不會被拆開（例如 NBT）。
     */
    public static void run(Minecraft mc, String raw, int repeat) {
        if (raw == null || mc.player == null) return;

        List<String> parts = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        int depth = 0;
        for (char ch : raw.toCharArray()) {
            if (ch == '[' || ch == '{') depth++;
            else if (ch == ']' || ch == '}') depth = Math.max(0, depth - 1);
            if (ch == ';' && depth == 0) {
                parts.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(ch);
            }
        }
        parts.add(cur.toString());

        Task task = new Task();
        int times = Math.max(1, repeat);
        for (int i = 0; i < times; i++) {
            task.queue.addAll(parts);
        }
        tasks.add(task); // 新任務立刻開始，不用等其他任務
    }

    /** 每個 client tick 呼叫一次，所有任務各自往前推進 */
    public static void tick(Minecraft mc) {
        if (mc.player == null) {
            tasks.clear();
            return;
        }
        java.util.Iterator<Task> it = tasks.iterator();
        while (it.hasNext()) {
            Task t = it.next();
            if (t.cooldown > 0) {
                t.cooldown--;
                continue;
            }
            String next = t.queue.poll();
            if (next == null) {
                it.remove(); // 這個任務跑完了
                continue;
            }
            String c = next.trim();
            if (c.toLowerCase().startsWith("wait ")) {
                try {
                    t.cooldown = Integer.parseInt(c.substring(5).trim());
                } catch (NumberFormatException ignored) {
                }
                continue;
            }
            send(mc, c);
            t.cooldown = DEFAULT_DELAY;
        }
    }

    /** 停止所有進行中的任務（已送出的指令不會收回） */
    public static void cancelAll() {
        tasks.clear();
    }

    /** 目前同時在跑的任務數 */
    public static int runningCount() {
        return tasks.size();
    }

    /** 把一串用 ; 分隔的指令拆成清單（方括號、大括號裡的 ; 不拆） */
    public static List<String> splitCommands(String raw) {
        List<String> parts = new ArrayList<>();
        if (raw == null) return parts;
        StringBuilder cur = new StringBuilder();
        int depth = 0;
        for (char ch : raw.toCharArray()) {
            if (ch == '[' || ch == '{') depth++;
            else if (ch == ']' || ch == '}') depth = Math.max(0, depth - 1);
            if (ch == ';' && depth == 0) {
                parts.add(cur.toString().trim());
                cur.setLength(0);
            } else {
                cur.append(ch);
            }
        }
        parts.add(cur.toString().trim());
        return parts;
    }

    private static void send(Minecraft mc, String raw) {
        String c = raw.trim();
        if (c.startsWith("/")) c = c.substring(1);
        if (c.isEmpty()) return;
        mc.player.connection.sendCommand(c);
    }
}
