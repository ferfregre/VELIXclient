package dev.velix.ui;

/** Placeholder settings only: nothing here changes the game. */
final class Module {
    static final String[] MODES = {"Вариант A", "Вариант B", "Вариант C"};
    final String name;
    boolean enabled, open;
    float enabledAnim, openAnim;
    final float[] values = {0.3f, 0.65f};
    final float[] shown = {0, 0};
    int mode;

    Module(String name) { this.name = name; }
}
