package dev.velix.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<>();
    private ModuleManager() {}
    public static <T extends Module> T register(T module) {
        if (MODULES.stream().noneMatch(m -> m.getClass() == module.getClass())) MODULES.add(module);
        return module;
    }
    public static List<Module> getModules() { return Collections.unmodifiableList(MODULES); }
    public static void tickAll() { for (Module module : MODULES) if (module.isEnabled()) module.tick(); }
    public static <T extends Module> T get(Class<T> type) {
        return MODULES.stream().filter(type::isInstance).map(type::cast).findFirst().orElse(null);
    }
}
