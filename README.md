# VELIX Client (Fabric, Minecraft 26.3)

Нужно: JDK 25, Fabric Loader 0.20.1+, Fabric API 0.170.0+26.3.

Сборка: Windows `gradlew.bat build`, Linux/macOS `./gradlew build`.
Готовый мод: `build/libs/velix-client-1.1.0.jar` -> в папку `mods` вместе с Fabric API.

В игре: Right Shift открывает ClickGUI. ЛКМ по модулю переключает тумблер,
ПКМ или «+» раскрывает настройки, окно перетаскивается за верхнюю полосу.

В Combat добавлен KillAura: выбор ближайшего видимого игрока в радиусе 4 блоков и атака при наведении при готовом cooldown. В настройках KillAura доступны дистанция 2–6 блоков и задержка атаки 100–1000 мс. Угол наведения по умолчанию 12°. Silent Rotation: серверные yaw/pitch подставляются только на время отправки движения, затем углы камеры восстанавливаются. WASD MoveFix корректирует вектор движения относительно серверного yaw при активной Silent Rotation.
AltManager хранит только офлайн-ники.

Отрисовка: свои шейдеры (src/main/resources/assets/velix/shaders) и свой SDF-шрифт. HUD: водяной знак, список включённых модулей, координаты и скорость.
