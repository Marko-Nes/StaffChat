<div align="center">
  <img src="icon.png" alt="StaffChat Icon" width="128" height="128" />
  <h1>StaffChat</h1>
  <p>Lightweight, private, and high-performance Staff Chat &amp; Admin Chat plugin for <strong>Paper 1.21.11</strong>.</p>
  <p>
    <strong>Author:</strong> whymarko (<a href="https://github.com/Marko-Nes">Marko-Nes</a>) &bull;
    <strong>Discord:</strong> <code>whymarko</code> &bull;
    <strong>Platform:</strong> Paper 1.21.11 (Java 21)
  </p>
</div>

---

## Download

1. Go to the [Releases](https://github.com/Marko-Nes/StaffChat/releases/latest) page.
2. Download `StaffChat-1.0.0.jar`.
3. Drop it into your server's `plugins/` folder.
4. Restart your Paper 1.21.11 server.

> No configuration file or extra dependencies required. Works seamlessly with **LuckPerms**.

---

## Features

- **Two isolated private channels:**
  - **`STAFFCHAT`** (bold red `#FF5555`) — `/staffchat` or `/sc`
  - **`ADMINCHAT`** (bold dark red `#AA0000`) — `/adminchat` or `/ac`
- **Toggle or one-shot messaging:**
  - Run `/sc` or `/ac` alone to toggle channel mode on/off (or switch cleanly between channels).
  - Run `/sc <message>` or `/ac <message>` to send a single message **without** changing your toggle state.
- **Strict permission privacy:**
  - Only online players with the matching channel permission (plus server console) see messages.
  - Cancels `AsyncChatEvent` fail-closed before checking permissions, so private messages cannot leak to public chat even if a player's permission is revoked mid-session.
  - Treats player input as literal text (no MiniMessage tag or click-event injection).
- **Optimized for long uptimes:**
  - Zero repeating tasks/schedulers and zero runtime dependencies.
  - Pre-cached immutable Adventure `Component`s; formatted message built once per message and shared across permitted recipients.
  - Thread-safe `ConcurrentHashMap<UUID, ChatChannel>` cleaned up automatically on `PlayerQuitEvent` and plugin disable.

---

## Commands & Permissions

| Command | Alias | Permission | Description |
| --- | --- | --- | --- |
| `/staffchat` | `/sc` | `staffchat.staff` | Toggle Staff Chat on/off |
| `/staffchat <msg>` | `/sc <msg>` | `staffchat.staff` | Send a one-shot Staff Chat message without toggling |
| `/adminchat` | `/ac` | `staffchat.admin` | Toggle Admin Chat on/off |
| `/adminchat <msg>` | `/ac <msg>` | `staffchat.admin` | Send a one-shot Admin Chat message without toggling |

### LuckPerms Setup Examples

```text
/lp group helper permission set staffchat.staff true
/lp group mod permission set staffchat.staff true
/lp group admin permission set staffchat.staff true
/lp group admin permission set staffchat.admin true
```

Both permissions default to `op` when no permission plugin overrides them.

---

## Requirements

- **Server Software:** Paper `1.21.11` (or compatible fork supporting Paper 1.21.11 plugin API)
- **Java:** Java 21
- **Recommended:** [LuckPerms](https://luckperms.net/) for managing permissions

---

## License

Copyright (c) 2026 **Marko-Nes (whymarko)**. **All Rights Reserved.**

You are welcome to download the official release JAR from this repository and run it on your Minecraft server. Copying, re-uploading, reselling, redistributing, or claiming this plugin as your own is strictly prohibited. See [LICENSE](LICENSE) for full terms.
