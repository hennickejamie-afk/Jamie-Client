# Jamie Client – Minecraft 1.21.11

Dieses Projekt ist ein Fabric-Mod für Minecraft Java 1.21.11 und Java 21.

## So bekommst du die fertige Mod-JAR

1. Öffne https://github.com/new und melde dich bei GitHub an.
2. Erstelle ein Repository, z. B. `Jamie-Client`. Lass es zunächst leer.
3. Lade den **gesamten Inhalt** dieses ZIP-Archivs in das Repository hoch. Wichtig: Auch den Ordner `.github` mit hochladen.
4. Öffne im Repository den Reiter **Actions** und wähle **Jamie Client bauen**.
5. Klicke auf **Run workflow**. Warte, bis der Lauf abgeschlossen ist.
6. Öffne den abgeschlossenen Lauf. Unter **Artifacts** findest du `Jamie-Client-1.21.11`. Lade es herunter und entpacke es.
7. Lege `Jamie-Client-1.21.11.jar` in den `mods`-Ordner deiner Fabric-Installation für Minecraft 1.21.11. Fabric API muss dort ebenfalls liegen.
8. Starte Minecraft mit Fabric 1.21.11.

## Tasten

- Rechte Umschalttaste: Client-Menü
- `[` und `]`: Bau-Auswahl-Ecken
- `P`: Vorschau
- `R`: Parkour

## Wichtig

Der Build wird von GitHub Actions durchgeführt. Der Quellcode wurde hier nicht in Minecraft gestartet oder vollständig getestet. Ein erfolgreicher Build bestätigt, dass die JAR erstellt wurde, aber nicht automatisch, dass jede Funktion im Spiel fehlerfrei läuft.
