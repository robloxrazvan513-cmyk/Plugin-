package ro.hunternetwork.huntermotd;

import com.google.inject.Inject;
import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.proxy.ProxyPingEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.server.ServerPing;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.slf4j.Logger;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Plugin(
    id = "huntermotd",
    name = "HunterMOTD",
    version = "1.0.0",
    description = "Custom MOTD and server-list hover for Hunter Network",
    authors = {"Hunter Network"}
)
public final class HunterMOTD {
    private static final MiniMessage MINI = MiniMessage.miniMessage();
    private static final LegacyComponentSerializer LEGACY =
        LegacyComponentSerializer.builder().character('§').hexColors().build();

    private final ProxyServer server;
    private final Logger logger;
    private final Path dataDirectory;
    private volatile Settings settings;

    @Inject
    public HunterMOTD(ProxyServer server, Logger logger, @com.velocitypowered.api.plugin.annotation.DataDirectory Path dataDirectory) {
        this.server = server;
        this.logger = logger;
        this.dataDirectory = dataDirectory;
    }

    @Subscribe
    public void onProxyInitialize(ProxyInitializeEvent event) {
        reloadConfig();
        server.getCommandManager().register("huntermotd", new ReloadCommand());
        logger.info("HunterMOTD enabled.");
    }

    @Subscribe
    public void onProxyPing(ProxyPingEvent event) {
        Settings current = settings;
        if (current == null) return;

        Component motd = MINI.deserialize(current.motdLine1())
            .append(Component.newline())
            .append(MINI.deserialize(current.motdLine2()));

        List<ServerPing.SamplePlayer> sample = new ArrayList<>();
        int index = 0;
        for (String line : current.hoverLines()) {
            // The status protocol exposes sample entries as profile-name strings, not Components.
            // Legacy formatting is used as the best-effort representation supported by this API.
            String rendered = LEGACY.serialize(MINI.deserialize(line));
            UUID id = UUID.nameUUIDFromBytes(("huntermotd-" + index++ + "-" + line)
                .getBytes(StandardCharsets.UTF_8));
            sample.add(new ServerPing.SamplePlayer(rendered, id));
        }

        ServerPing updated = event.getPing().asBuilder()
            .description(motd)
            .clearSamplePlayers()
            .samplePlayers(sample)
            .build();
        event.setPing(updated);
    }

    private synchronized boolean reloadConfig() {
        try {
            Files.createDirectories(dataDirectory);
            Path configFile = dataDirectory.resolve("config.yml");

            if (Files.notExists(configFile)) {
                try (InputStream in = getClass().getClassLoader().getResourceAsStream("config.yml")) {
                    if (in == null) {
                        logger.error("Default config.yml is missing from the plugin JAR.");
                        return false;
                    }
                    Files.copy(in, configFile);
                }
            }

            Yaml yaml = new Yaml(new SafeConstructor(new LoaderOptions()));
            Object loaded;
            try (InputStream in = Files.newInputStream(configFile)) {
                loaded = yaml.load(in);
            }
            if (!(loaded instanceof Map<?, ?> map)) {
                throw new IllegalArgumentException("config.yml must contain a YAML mapping.");
            }

            String line1 = value(map, "motd-line-1",
                "<gradient:#ff3b3b:#ff9900><bold>HUNTER NETWORK</bold></gradient>");
            String line2 = value(map, "motd-line-2", "<gray>Hunter Network</gray>");

            List<String> hover = new ArrayList<>();
            Object rawHover = map.get("hover-lines");
            if (rawHover instanceof List<?> list) {
                for (Object item : list) hover.add(item == null ? "" : item.toString());
            }
            if (hover.isEmpty()) hover.add("<gold>Server Links:</gold>");

            // Validate MiniMessage now so a malformed config does not break every ping.
            MINI.deserialize(line1);
            MINI.deserialize(line2);
            for (String line : hover) MINI.deserialize(line);

            settings = new Settings(line1, line2, List.copyOf(hover));
            logger.info("HunterMOTD config loaded from {}", configFile);
            return true;
        } catch (Exception exception) {
            logger.error("Could not load HunterMOTD config. Previous settings remain active.", exception);
            return false;
        }
    }

    private static String value(Map<?, ?> map, String key, String fallback) {
        Object value = map.get(key);
        return value == null ? fallback : value.toString();
    }

    private record Settings(String motdLine1, String motdLine2, List<String> hoverLines) {}

    private final class ReloadCommand implements SimpleCommand {
        @Override
        public void execute(Invocation invocation) {
            if (!invocation.source().hasPermission("huntermotd.reload")) {
                invocation.source().sendMessage(MINI.deserialize("<red>Nu ai permisiunea huntermotd.reload.</red>"));
                return;
            }

            if (reloadConfig()) {
                invocation.source().sendMessage(MINI.deserialize("<green>HunterMOTD: config.yml a fost reîncărcat!</green>"));
            } else {
                invocation.source().sendMessage(MINI.deserialize("<red>Reîncărcarea a eșuat. Verifică consola.</red>"));
            }
        }

        @Override
        public List<String> suggest(Invocation invocation) {
            return List.of("reload");
        }
    }
}
