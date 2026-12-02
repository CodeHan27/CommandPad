# CommandPad

**中文** | [English](#english)

Minecraft 26.2 的 Fabric 客戶端 mod。按下快捷鍵開啟面板，一鍵執行一整串指令，特別適合管理 Carpet 假人。

## 功能

- 按 **K** 開啟指令面板，點按鈕就執行對應的指令
- 一條指令裡可以用 `;` 串接多條指令
- `wait 數字` 可以在中間插入等待（單位是 tick，20 tick = 1 秒）
- 可設定每條指令的**重複次數**
- 多個任務可以**同時**執行，不用等前一個跑完
- 按 **J** 隨時停止所有進行中的任務
- 可調整指令順序，並有大的編輯頁（一行一個指令）
- 指令儲存在 `config/commandpad.json`，可直接複製到另一台電腦

## 需求

- Minecraft 26.2
- Fabric Loader 0.19.1 以上
- Fabric API（26.2 版）
- Java 25

只需要安裝在**客戶端**，伺服器不用裝。指令是以你的身分送出，就像在聊天欄輸入一樣，所以你要有執行那些指令的權限。

## 安裝

1. 安裝 Fabric Loader 與 Fabric API
2. 到 [Releases](../../releases) 下載 `commandpad-版本.jar`
3. 放進 `.minecraft/mods`
4. 進入遊戲，按 **K**

## 使用方式

1. 按 **K** 開啟面板，點「編輯」新增指令
2. 在編輯頁填名稱、指令、次數；按指令欄右邊的 **▼** 可展開大的編輯頁
3. 回到面板，點該指令的按鈕即可執行

### 指令語法

```
/player bot spawn at X Y Z facing 旋轉 俯仰 in minecraft:overworld; wait 40; /player bot sneak; wait 1000; /player bot kill
```

- 開頭的 `/` 可寫可不寫
- 每條指令之間預設等待 10 tick
- `wait 40` 會再額外等待 40 tick
- 方括號 `[ ]` 與大括號 `{ }` 裡的 `;` 不會被拆開（例如 NBT）
- 單一指令內的詞與詞之間只能有一個空格

### 快捷鍵

| 按鍵 | 功能 |
|---|---|
| K | 開啟指令面板 |
| J | 停止所有執行中的指令 |

兩個快捷鍵都能在「控制 → 按鍵設定」裡修改。

### 注意事項

- 停止只會讓後面的指令不再送出，已送出的不會收回。例如在等待途中停止，後面的 `kill` 不會執行，假人會留在場上。
- 離開世界時，所有進行中的任務會被清除。
- 目前介面只有中文。

## 建置

```
./gradlew build
```

成品在 `build/libs/`。

## 授權

CC0-1.0

---

<a name="english"></a>

# CommandPad (English)

A client-side Fabric mod for Minecraft 26.2. Press a key to open a panel and run a whole list of commands with one click. Built for managing Carpet fake players.

## Features

- Press **K** to open the command panel; click a button to run its commands
- Chain multiple commands in one entry with `;`
- `wait N` inserts a delay (in ticks; 20 ticks = 1 second)
- Set a **repeat count** for each entry
- Multiple tasks run **concurrently**, no need to wait for the previous one
- Press **J** to stop all running tasks at any time
- Reorder entries, and use the large editor (one command per line)
- Commands are saved in `config/commandpad.json`, so you can copy it to another computer

## Requirements

- Minecraft 26.2
- Fabric Loader 0.19.1 or newer
- Fabric API (for 26.2)
- Java 25

Install it on the **client only**; the server does not need it. Commands are sent as you, exactly as if you typed them in chat, so you need permission to run them.

## Installation

1. Install Fabric Loader and Fabric API
2. Download `commandpad-<version>.jar` from [Releases](../../releases)
3. Put it in `.minecraft/mods`
4. Launch the game and press **K**

## Usage

1. Press **K** to open the panel, then click "編輯" (Edit) to add entries
2. Fill in the name, command and repeat count; click the **▼** next to the command field to open the large editor
3. Go back to the panel and click an entry's button to run it

### Command syntax

```
/player bot spawn at X Y Z facing yaw pitch in minecraft:overworld; wait 40; /player bot sneak; wait 1000; /player bot kill
```

- The leading `/` is optional
- There is a 10-tick delay between commands by default
- `wait 40` adds an extra 40-tick delay
- A `;` inside `[ ]` or `{ }` is not treated as a separator (e.g. NBT)
- Use only a single space between words within one command

### Keybinds

| Key | Action |
|---|---|
| K | Open the command panel |
| J | Stop all running commands |

Both can be changed in Controls → Key Binds.

### Notes

- Stopping only prevents the remaining commands from being sent; commands already sent are not undone. For example, if you stop while waiting, a later `kill` will not run and the fake player stays.
- Leaving the world clears all running tasks.
- The in-game UI is currently Chinese only.

## Building

```
./gradlew build
```

The jar is in `build/libs/`.

## License

CC0-1.0
