# HunterMOTD — Minecraft MOTD Plugin

**HunterMOTD** is a Minecraft server MOTD plugin project with two separate editions: a standalone **Bukkit plugin for Spigot, Paper and Purpur**, and a **Velocity proxy plugin**. Customize the message players see in the Minecraft multiplayer server list and give your network a clear, professional first impression.

- **Spigot / Paper / Purpur:** use the Bukkit edition in the backend server's `plugins/` folder.
- **Velocity:** use the Velocity edition in the proxy's `plugins/` folder.
- **No Velocity required** for the Bukkit edition.

> Choose the JAR that matches your server software. The Bukkit and Velocity JARs are not interchangeable.

## Editions and features

| Edition | Server software | MOTD customization | Reload command |
|---|---|---|---|
| Bukkit | Spigot, Paper, Purpur | Configurable server-list MOTD with Minecraft color codes | `/huntermotd reload` |
| Velocity | Velocity Proxy | Two configurable MOTD lines and configurable sample-player hover rows | `/huntermotd reload` |

### Bukkit edition — Spigot, Paper and Purpur

The Bukkit edition is a standalone Minecraft server plugin. It does not require a proxy.

- Configure the server-list MOTD in `plugins/HunterMOTD/config.yml`.
- Use standard Minecraft ampersand color codes, such as `&c`, `&6`, `&b`, and `&l`.
- Reload the configuration without restarting the server.
- Permission: `huntermotd.reload` (default: operators).

**Install**
1. Download the Bukkit JAR from the project's GitHub Actions build artifact or the published plugin download, when available.
2. Place the Bukkit JAR in the Minecraft server's `plugins/` directory.
3. Start or restart the server.
4. Edit `plugins/HunterMOTD/config.yml`.
5. Run `/huntermotd reload`.

Example configuration:

```yaml
motd: "&c&lHUNTER NETWORK &8| &fSMP &c&lPVP"
```

### Velocity edition — Minecraft proxy

The Velocity edition is designed specifically for a Velocity proxy. It is not a Bukkit plugin and should not be placed in a Spigot, Paper, or Purpur backend server's plugins folder.

- Configure two MOTD lines using MiniMessage formatting.
- Configure sample-player rows shown in the server-list hover area.
- Reload the configuration with `/huntermotd reload`.
- Permission: `huntermotd.reload`.

**Install**
1. Download the Velocity JAR.
2. Place it in the Velocity proxy's `plugins/` directory.
3. Start or restart the proxy.
4. Edit `plugins/huntermotd/config.yml`.
5. Run `/huntermotd reload`.

**Compatibility note:** Velocity sample-player entries are profile-name strings in the server-list protocol. The plugin converts MiniMessage formatting to legacy text as a best-effort representation. Client rendering of formatting in those entries may vary; this is not an arbitrary Adventure-component tooltip or native clickable Server Links feature.

## Commands and permissions

| Command | Description | Permission |
|---|---|---|
| `/huntermotd reload` | Reloads the plugin configuration | `huntermotd.reload` |

The reload permission defaults to server operators.

## Build from source

The project contains separate Maven modules/builds. Build the edition you intend to use.

### Bukkit (Spigot / Paper / Purpur)

From the repository root:

```bash
mvn -f bukkit/pom.xml clean package
```

The output JAR is created in `bukkit/target/`.

### Velocity

From the repository root:

```bash
mvn clean package
```

The output JAR is created in `target/`. The current Velocity build targets Java 25 and Velocity API 4.3.1; use a compatible Java 25 build environment.

## Downloads and project links

- **SpigotMC resource:** https://www.spigotmc.org/resources/huntermotd.142255/
- **GitHub source code:** https://github.com/robloxrazvan513-cmyk/Plugin-
- **GitHub Actions builds:** https://github.com/robloxrazvan513-cmyk/Plugin-/actions

## Support and contributions

If you find a bug or have a feature request, open an issue in this repository and include:
- The edition you are using (Bukkit or Velocity).
- Your Minecraft server software and version.
- Your Java version.
- Relevant console errors and steps to reproduce the issue.

## About HunterMOTD

HunterMOTD is developed by **Hunter Network**. The goal is to provide a straightforward MOTD customization option for Minecraft server owners, whether they run a standalone Bukkit-based server or a Velocity proxy network.
