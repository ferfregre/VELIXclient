package com.velix.module;

import java.util.ArrayList;
import java.util.List;

public final class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<>();

    public static void register(Module m) { MODULES.add(m); }

    public static void tickAll() {
        for (Module m : MODULES) if (m.enabled) m.tick();
    }

    public static List<Module> getModules() { return MODULES; }

    @SuppressWarnings("unchecked")
    public static <T extends Module> T get(Class<T> type) {
        for (Module m : MODULES) if (type.isInstance(m)) return (T) m;
        return null;
    }
}
