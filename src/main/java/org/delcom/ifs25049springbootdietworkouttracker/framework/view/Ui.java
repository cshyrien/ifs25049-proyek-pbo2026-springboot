package org.delcom.ifs25049springbootdietworkouttracker.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;

/** Fungsi bantu kecil untuk membangun komponen tampilan yang sering dipakai. */
final class Ui {

    private Ui() {
    }

    static void success(String message) {
        Notification.show(message, 3000, Notification.Position.BOTTOM_START)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    static void error(String message) {
        Notification.show(message, 5000, Notification.Position.BOTTOM_START)
                .addThemeVariants(NotificationVariant.LUMO_ERROR);
    }

    static void warn(String message) {
        Notification.show(message, 6000, Notification.Position.BOTTOM_START)
                .addThemeVariants(NotificationVariant.LUMO_WARNING);
    }

    /** Kartu angka ringkas. Variasi: sky, pink, mint, sand. */
    static Div statCard(String label, String value, String hint, String variant) {
        Span labelSpan = new Span(label);
        labelSpan.addClassName("dw-stat-label");
        Span valueSpan = new Span(value);
        valueSpan.addClassName("dw-stat-value");
        Span hintSpan = new Span(hint);
        hintSpan.addClassName("dw-stat-hint");
        Div card = new Div(labelSpan, valueSpan, hintSpan);
        card.addClassNames("dw-stat", "dw-stat--" + variant);
        return card;
    }

    /** Batang progres; lebar dibatasi 100 persen tetapi teks menampilkan nilai sebenarnya. */
    static Div progress(String label, String valueText, int percent) {
        int capped = Math.max(0, Math.min(100, percent));
        Span name = new Span(label);
        name.addClassName("dw-progress-label");
        Span value = new Span(valueText);
        value.addClassName("dw-progress-value");
        Div head = new Div(name, value);
        head.addClassName("dw-progress-head");

        Div fill = new Div();
        fill.addClassName("dw-progress-fill");
        fill.getStyle().set("width", capped + "%");
        Div track = new Div(fill);
        track.addClassName("dw-progress-track");
        track.getElement().setAttribute("role", "progressbar");
        track.getElement().setAttribute("aria-label", label);
        track.getElement().setAttribute("aria-valuemin", "0");
        track.getElement().setAttribute("aria-valuemax", "100");
        track.getElement().setAttribute("aria-valuenow", String.valueOf(capped));

        Div box = new Div(head, track);
        box.addClassName("dw-progress");
        return box;
    }

    /** Bagian halaman bertajuk H2 dengan keterangan opsional. */
    static Div section(String title, String subtitle, Component... content) {
        H2 heading = new H2(title);
        heading.addClassName("dw-section-title");
        Div section = new Div(heading);
        section.addClassName("dw-section");
        if (subtitle != null && !subtitle.isBlank()) {
            Paragraph sub = new Paragraph(subtitle);
            sub.addClassName("dw-muted");
            section.add(sub);
        }
        section.add(content);
        return section;
    }

    /** Label kecil berwarna. Variasi: sky, pink, mint, sand. */
    static Span chip(String text, String variant) {
        Span chip = new Span(text);
        chip.addClassNames("dw-chip", "dw-chip--" + variant);
        return chip;
    }

    static Paragraph muted(String text) {
        Paragraph paragraph = new Paragraph(text);
        paragraph.addClassName("dw-muted");
        return paragraph;
    }

        /** Dialog konfirmasi sebelum menghapus data. */
    static void confirmDelete(String itemName, Runnable onConfirm) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Konfirmasi Hapus");
        dialog.add(new Paragraph("Apakah kamu yakin ingin menghapus \"" + itemName + "\"?"));
        Button cancel = new Button("Batal", e -> dialog.close());
        Button delete = new Button("Hapus", e -> {
            dialog.close();
            onConfirm.run();
        });
        delete.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        dialog.getFooter().add(cancel, delete);
        dialog.open();
    }
}
