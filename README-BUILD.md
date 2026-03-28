# LAC 2.0 für Minecraft 26.1

Dieses Paket ist auf einen einfachen Build unter macOS + Docker ausgelegt.

## Bauen

```bash
chmod +x build-with-docker.sh
./build-with-docker.sh
```

Standard-Zielordner für die fertige JAR:

```bash
~/minecraft-server/plugins
```

Einen anderen Zielordner kannst du so setzen:

```bash
PLUGIN_DIR=/dein/pfad/zu/plugins ./build-with-docker.sh
```

## Warum dieses Paket anders ist

- kein Gradle-Wrapper nötig
- Build läuft direkt im offiziellen `gradle:9.4.0-jdk25`-Container
- frisches `GRADLE_USER_HOME`, damit keine alten nativen Gradle-Dateien stören
- kompiliert gegen `spigot-api:26.1-R0.1-SNAPSHOT`
