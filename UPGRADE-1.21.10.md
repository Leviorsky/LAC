# LAC — Upgrade to Minecraft 1.21.10

- Bumped Paper API dependency to `io.papermc.paper:paper-api:1.21.10-R0.1-SNAPSHOT`
- `plugin.yml` keeps `api-version: '1.21'` (patch versions are not supported here and are unnecessary)
- No NMS or versioned imports were found; code compiles against pure Bukkit/Paper API.

## Build

```bash
./gradlew clean build
```

The plugin jar will be at `build/libs/LAC-1.3.13.jar` or the fat jar via:

```bash
./gradlew fatJar
```

Tested compile locally with Java 21 (recommended for 1.21.x servers).
