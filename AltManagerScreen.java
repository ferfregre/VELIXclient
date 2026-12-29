package dev.velix.ui;

import dev.velix.render.Draw;
import com.google.gson.Gson;
import com.mojang.blaze3d.platform.InputConstants;
import dev.velix.mixin.MinecraftAccessor;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.User;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

/** Offline nicknames only. No passwords or tokens are stored. */
public class AltManagerScreen extends VelixScreen {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("velix_alts.json");
    private static final int PER_PAGE = 5;
    private static User original;
    private final Screen parent;
    private final List<String> alts = new ArrayList<>();
    private EditBox input;
    private String status = "Офлайн-ники работают в одиночной игре и на серверах с online-mode=false";
    private int page;

    AltManagerScreen(Screen parent) {
        super("AltManager");
        this.parent = parent;
        try {
            if (Files.exists(FILE)) {
                String[] saved = new Gson().fromJson(Files.readString(FILE), String[].class);
                if (saved != null) alts.addAll(List.of(saved));
            }
        } catch (IOException | RuntimeException e) {
            status = "Не удалось прочитать velix_alts.json";
        }
    }

    @Override
    protected void init() {
        String old = input == null ? "" : input.getValue();
        // Invisible vanilla box: it only receives typing, VELIX draws the field itself.
        input = new EditBox(font, -1000, -1000, 200, 20, Component.literal("Ник"));
        input.setMaxLength(16);
        input.setValue(old);
        addWidget(input);
        setInitialFocus(input);
    }

    @Override
    void content(float mx, float my) {
        d.image("logo", W / 2 - 34, 6, 68, 36, -1);
        d.center("AltManager", W / 2, 56, 18, Draw.TEXT, true);
        d.center("Сейчас: " + minecraft.getUser().getName(), W / 2, 76, 10, Draw.ACCENT2, false);
        int pages = Math.max(1, (alts.size() + PER_PAGE - 1) / PER_PAGE);
        page = Math.min(page, pages - 1);
        if (alts.isEmpty()) d.center("Впиши ник в поле и нажми «Добавить»", W / 2, 150, 11, Draw.MUTED, false);
        for (int i = page * PER_PAGE, row = 0; i < alts.size() && row < PER_PAGE; i++, row++) {
            String name = alts.get(i);
            float y = 92 + row * 36;
            d.rect(150, y, 340, 30, 9, 0xE0121726);
            d.text(name, 164, y + 15, 11, Draw.TEXT, true);
            button("Войти", 346, y + 4, 80, 22, mx, my, () -> login(name));
            button("×", 454, y + 4, 28, 22, mx, my, () -> { alts.remove(name); save(); });
        }
        if (pages > 1) {
            button("‹", 108, 156, 30, 30, mx, my, () -> page = Math.max(0, page - 1));
            button("›", 502, 156, 30, 30, mx, my, () -> page = Math.min(pages - 1, page + 1));
        }
        d.rect(149, 243, 342, 28, 9, Draw.ACCENT);
        d.rect(150, 244, 340, 26, 8, 0xFF0E1220);
        String typed = input.getValue();
        d.text(typed.isEmpty() ? "Введи ник..." : typed, 162, 257, 11, typed.isEmpty() ? Draw.MUTED : Draw.TEXT, false);
        if (System.currentTimeMillis() / 500 % 2 == 0) d.rect(163 + d.width(typed, 11, false), 250, 1, 14, 0, Draw.ACCENT2);
        button("Добавить", 150, 278, 108, 28, mx, my, this::add);
        button("Случайный", 266, 278, 108, 28, mx, my,
                () -> input.setValue("Velix_" + ThreadLocalRandom.current().nextInt(1000, 10000)));
        button("Назад", 382, 278, 108, 28, mx, my, this::onClose);
        if (original != null) button("Вернуть свой аккаунт", 230, 314, 180, 24, mx, my, () -> {
            ((MinecraftAccessor) minecraft).velix$setUser(original);
            status = "Основной аккаунт восстановлен";
        });
        d.center(status, W / 2, 352, 9, Draw.MUTED, false);
    }

    private void add() {
        String name = input.getValue().trim();
        if (!name.matches("[A-Za-z0-9_]{3,16}")) status = "Ник: 3–16 символов, латиница, цифры и _";
        else if (alts.stream().anyMatch(name::equalsIgnoreCase)) status = "Такой ник уже есть";
        else {
            alts.add(name);
            input.setValue("");
            status = "Добавлен " + name;
            save();
        }
    }

    private void login(String name) {
        if (original == null) original = minecraft.getUser();
        ((MinecraftAccessor) minecraft).velix$setUser(new User(name, UUIDUtil.createOfflinePlayerUUID(name),
                "0", Optional.empty(), Optional.empty()));
        status = "Выбран офлайн-аккаунт " + name;
    }

    private void save() {
        try {
            Files.writeString(FILE, new Gson().toJson(alts));
        } catch (IOException e) {
            status = "Не удалось сохранить список";
        }
    }

    @Override
    public boolean keyPressed(KeyEvent e) {
        if (e.key() == InputConstants.KEY_RETURN) {
            add();
            return true;
        }
        setFocused(input);
        return super.keyPressed(e);
    }

    @Override
    public void onClose() { minecraft.gui.setScreen(parent); }
}
