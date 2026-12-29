# VELIX Client (Fabric, Minecraft 26.3)

Нужно: JDK 25, Fabric Loader 0.20.1+, Fabric API 0.170.0+26.3.

Сборка: Windows `gradlew.bat build`, Linux/macOS `./gradlew build`.
Готовый мод: `build/libs/velix-client-1.1.0.jar` -> в папку `mods` вместе с Fabric API.

В игре: Right Shift открывает ClickGUI. ЛКМ по модулю переключает тумблер,
ПКМ или «+» раскрывает настройки, окно перетаскивается за верхнюю полосу.

Все модули и настройки пустые: игру они не меняют.
AltManager хранит только офлайн-ники.

Отрисовка: свои шейдеры (src/main/resources/assets/velix/shaders) и свой SDF-шрифт. HUD: водяной знак, список включённых модулей, координаты и скорость.
