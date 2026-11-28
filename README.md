# Blanc Client (Fabric, Minecraft 1.21.11)

All-in-one Client-Mod mit schwarz-weißer GUI und Yin-Yang-Logo.
Menü öffnen: **Rechte Shift-Taste** (in den Steuerungs-Einstellungen änderbar).

## Jar mit GitHub bauen
1. Neues GitHub-Repo erstellen und diesen Ordner hochladen (inkl. `.github`).
2. Tab **Actions** -> "Build Blanc" läuft automatisch (oder "Run workflow").
3. Fertigen Run öffnen -> unten bei **Artifacts** `Blanc-1.21.11` herunterladen.
4. Die `blanc-1.0.0+1.21.11.jar` (NICHT die `-sources.jar`) in den `mods`-Ordner legen.
   Du brauchst Fabric Loader >= 0.18.1 und die Fabric API für 1.21.11.

## Mods hinzufügen
In `ModuleManager.init()` ein neues `Module` registrieren. Beispiele stehen in `modules/Modules.java`.
