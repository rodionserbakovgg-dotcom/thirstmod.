package com.example.vapemod;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Зажата ли у игрока клавиша бега (Ctrl) во время затяжки. Состояние приходит с клиента пакетом. */
public final class ModeState {
    private static final Set<UUID> DOWN = ConcurrentHashMap.newKeySet();

    private ModeState() {}

    public static void set(UUID id, boolean down) {
        if (down) DOWN.add(id);
        else DOWN.remove(id);
    }

    public static boolean isDown(UUID id) {
        return DOWN.contains(id);
    }
}
