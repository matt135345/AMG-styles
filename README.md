# AMG Style – Fabric-Client-Mod für Minecraft 26.2

Schwarzes, mittelgroßes GUI (Taste **B**, änderbar unter Steuerung) mit Hub, Texturepack-Verwaltung, Hit Color, HUD und Partikel-Effekten.

## WICHTIG: Teststatus (ehrlich)
- Der Code wurde **nicht in Minecraft 26.2 ausgeführt** und **nicht mit Gradle/Loom gegen die echten Minecraft-/Fabric-Jars gebaut** (in der Entstehungsumgebung war kein JDK 25 und kein Zugriff auf maven.fabricmc.net).
- Geprüft wurde: Kompilierung aller Quelldateien gegen selbstgeschriebene Platzhalter-Klassen (Syntax/Typen der eigenen Logik) sowie Tests der Pack-Logik (Validierung, Import, Umbenennen, Löschen, Aktivieren, Speicherung über Neustarts, Zusammenführen, Vorschau).
- Nicht geprüft: Alle Aufrufe in Minecraft/Fabric-APIs. Beim ersten echten Build können Compile-Fehler auftreten, wenn ein Methodenname in 26.2 abweicht. Schicke das Build-Log, dann wird es korrigiert.

## Jar bauen
**Variante A – GitHub (kein Setup):** Projekt in ein GitHub-Repo hochladen → Reiter *Actions* → Workflow „build" läuft → Artefakt `AMG-Style-jar` herunterladen.

**Variante B – lokal:** JDK 25 installieren, im Projektordner `./gradlew build` (Windows: `gradlew.bat build`). Die Jar liegt in `build/libs/AMG-Style-1.1.0.jar` (nicht die `-sources`-Datei).

## Installation
1. Fabric Loader (≥ 0.19.1) für 26.2 installieren, Fabric API 0.154.0+26.2 in `mods`.
2. `AMG-Style-1.1.0.jar` in `.minecraft/mods`.
3. Spiel starten, **B** drücken.

## Funktionen
- Hub: COMBAT, VISUALS, HUD, COSMETICS, UTILITY, SETTINGS; „x / y aktiv", Stil Neu/Pur/Clean, Alle Module, Suche, FPS- und „Menü x ms"-Anzeige. Bedienung per Maus und Tastatur (1–6, Pfeile, Tab, Esc = zurück, B = schließen).
- Style-Seiten (Schwerter, Crystals, Totems, Rüstung, Perlen, Gapples, Tränke, XP, Obsidian, Anker, Glowstone, Cobwebs, Äxte, Spitzhacken, Maces, Wind Charges, Schilde, Elytren, Glint, Feuer, Herzen, Hunger, Hotbar, Fadenkreuz, Inventar, Sky, Schrift, Stein, Cobble, Gras, Sounds): Kachel-Raster, STANDARD-Kachel, Klick = auswählen, Doppelklick = anwenden, ✓ für aktiv, Favoriten, Filter, Umbenennen, Aktivieren/Deaktivieren, Löschen, Zurücksetzen.
- Packs: Import per Dateidialog oder Drag & Drop; Prüfung mit verständlichen Fehlermeldungen; dauerhaft in `.minecraft/config/amgstyle/packs/<kategorie>/`; Auswahl überlebt Neustarts. Angewendet wird über das Resource-Pack `amgstyle_active`, Neuladen nur bei Änderung.
- Hit Color: 12 Farben, eigener Farbwähler, Stärke, mit/ohne Rüstung-Vorschau.
- HUD: FPS, CPS, Koordinaten, Rüstung; verschiebbar (HUD-Editor); Text wird nur ~alle 150 ms neu berechnet.
- Effekte: Death Effects und Treffer-Partikel (Flammen, Seelenflammen, Herzen, End-Stäbe, Totem, Rauchwolke, Wolken, Feuerwerk) mit Test-Knopf.
- Import Manager: alle Packs aller Kategorien an einer Stelle.
- Einstellungen: GUI-Größe, Animationen und Tempo, Vorschau-Detail, Zurücksetzen.

## Nicht umgesetzt / Einschränkungen (klar gekennzeichnet)
- **Hitboxen**: nicht umgesetzt (braucht einen Render-Eingriff, der ohne Minecraft-Quellen nicht sicher prüfbar ist). Die Seite sagt das offen.
- **Hit Color**: nutzt einen optionalen Mixin auf `OverlayTexture`. Passt das Ziel in 26.2 nicht, wird er übersprungen (kein Absturz) und die Farbe bleibt Vanilla; die Statuszeile zeigt dann „wirkt nach Neustart" bzw. den Grund.
- Skin-Vorschau ist eine vereinfachte Figur, nicht dein echter Skin.
- Armor-HUD zeigt Text/Prozent, keine Item-Symbole. CPS zählt nur im Spiel.
- Eigene Schriftart wirkt nur über Packs der Kategorie „Schrift".
- Dateidialog nutzt LWJGL-TinyFD per Reflection; fehlt er, funktioniert Drag & Drop.
- Mögliche API-Abweichungen (unverifiziert): Eingabe-Events (`KeyEvent`, `MouseButtonEvent`, `CharacterEvent`), `PackRepository`/`Options.updateResourcePacks`, `pack.mcmeta`-Format (`min_format`/`max_format`), `ClientEntityEvents.ENTITY_UNLOAD`, `AttackEntityCallback`, Partikelnamen, `keyAttack`/`keyUse`.
