package org.delcom.ifs25049springbootdietworkouttracker.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;

/** Pembungkus kartu putih untuk isi halaman. */
final class PageCard {

    private PageCard() {
    }

    static Div wrap(Component... children) {
        return wrap(true, children);
    }

    static Div wrap(boolean fill, Component... children) {
        Div card = new Div(children);
        card.addClassName("dw-card");
        if (fill) {
            card.addClassName("dw-card--fill");
        }
        return card;
    }
}
