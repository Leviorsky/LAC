# Upgrade auf Minecraft 26.1

Geänderte Punkte:

- `build.gradle.kts`: `io.papermc.paper:paper-api` auf `26.1-R0.1-SNAPSHOT` angehoben
- `build.gradle.kts`: Java-Toolchain auf `25` angehoben
- `plugin.yml`: `api-version` auf `26.1` angehoben

Hinweise:

- Paper 26.1+ benötigt Java 25.
- Mojang hat ab 2026 das Versionsschema geändert: `26.1` ist der erste Java-Drop des Jahres 2026.
- Dieses Plugin nutzt nur reguläre Bukkit/Paper-APIs; zusätzliche NMS- oder Remapping-Anpassungen waren im Quelltext nicht nötig.
