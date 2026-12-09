package org.delcom.ifs25049springbootdietworkouttracker.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** Pilihan satu dari beberapa opsi berbentuk deretan tombol (ringan dan mudah diakses). */
class SegmentedControl<T> extends Div {
    private final Map<T, Button> buttons = new LinkedHashMap<>();
    private final List<Consumer<T>> listeners = new ArrayList<>();
    private T value;

    SegmentedControl(String ariaLabel, Map<T, String> options, T initial) {
        addClassName("dw-seg");
        getElement().setAttribute("role", "group");
        getElement().setAttribute("aria-label", ariaLabel);
        options.forEach((key, label) -> {
            Button button = new Button(label);
            button.addClassName("dw-seg-btn");
            button.addClickListener(event -> select(key, true));
            buttons.put(key, button);
            add(button);
        });
        select(initial, false);
    }

    T getValue() {
        return value;
    }

    void setValue(T newValue) {
        select(newValue, false);
    }

    void addValueChangeListener(Consumer<T> listener) {
        listeners.add(listener);
    }

    private void select(T newValue, boolean notify) {
        value = newValue;
        buttons.forEach((key, button) -> {
            boolean active = key.equals(newValue);
            button.setClassName("dw-seg-active", active);
            button.getElement().setAttribute("aria-pressed", String.valueOf(active));
        });
        if (notify) {
            listeners.forEach(listener -> listener.accept(newValue));
        }
    }
}
