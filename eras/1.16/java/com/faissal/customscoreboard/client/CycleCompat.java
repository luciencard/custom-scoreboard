package com.faissal.customscoreboard.client;

import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;

import java.util.function.Function;

/** Small copy of the CycleButton API from Minecraft 1.17+, for older versions. */
public final class CycleCompat<T> extends Button {
    public interface OnValueChange<T> { void onValueChange(CycleCompat<T> button, T value); }

    private final Component label;
    private final T[] values;
    private final Function<T, Component> names;
    private int index;

    private CycleCompat(int x, int y, int w, int h, Component label, T[] values, int index,
                        Function<T, Component> names, OnValueChange<T> listener) {
        super(x, y, w, h, TextComponent.EMPTY, b -> {});
        this.label = label; this.values = values; this.index = index; this.names = names;
        this.listener = listener;
        refresh();
    }

    private final OnValueChange<T> listener;

    @Override
    public void onPress() {
        index = (index + 1) % values.length;
        refresh();
        listener.onValueChange(this, values[index]);
    }

    private void refresh() {
        setMessage(new TextComponent("").append(label).append(": ").append(names.apply(values[index])));
    }

    public static <T> Builder<T> builder(Function<T, Component> names, T initial) { return new Builder<>(names, initial); }

    public static Builder<Boolean> onOffBuilder(boolean initial) {
        return new Builder<Boolean>(v -> v ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF, initial)
                .withValues(new Boolean[]{Boolean.TRUE, Boolean.FALSE});
    }

    public static final class Builder<T> {
        private final Function<T, Component> names;
        private final T initial;
        private T[] values;

        Builder(Function<T, Component> names, T initial) { this.names = names; this.initial = initial; }

        @SafeVarargs
        public final Builder<T> withValues(T... values) { this.values = values; return this; }

        public CycleCompat<T> create(int x, int y, int w, int h, Component label, OnValueChange<T> listener) {
            int idx = 0;
            for (int i = 0; i < values.length; i++) if (values[i].equals(initial)) idx = i;
            return new CycleCompat<>(x, y, w, h, label, values, idx, names, listener);
        }
    }
}
