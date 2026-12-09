package org.delcom.ifs25049springbootdietworkouttracker.framework.view;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.User;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IUserRepository;
import org.delcom.ifs25049springbootdietworkouttracker.framework.auth.AuthSession;
import org.delcom.ifs25049springbootdietworkouttracker.usecase.UserUseCase;

/** Halaman khusus admin: daftar pengguna terdaftar. */
@Route(value = "users", layout = MainLayout.class)
@PageTitle("Pengguna")
public class UsersView extends Div implements BeforeEnterObserver {
    private final IUserRepository userRepository;

    public UsersView(IUserRepository userRepository, UserUseCase userUseCase) {
        this.userRepository = userRepository;
        addClassName("dw-page");
        H1 title = new H1("Daftar Pengguna");
        title.addClassName("dw-page-title");
        Div list = new Div();
        list.addClassName("dw-card");
        for (User account : userUseCase.listUsers()) {
            Span name = new Span(account.getFullName());
            name.addClassName("dw-row-title");
            Span username = new Span("@" + account.getUsername());
            username.addClassName("dw-muted");
            Div info = new Div(name, username);
            info.addClassName("dw-row-info");
            Div actions = new Div(Ui.chip(account.getRole().name(), account.isAdmin() ? "pink" : "sky"));
            actions.addClassName("dw-row-actions");
            Div row = new Div(info, actions);
            row.addClassName("dw-row");
            list.add(row);
        }
        add(title, list);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        boolean admin = AuthSession.currentUser(userRepository).map(User::isAdmin).orElse(false);
        if (!admin) {
            event.forwardTo(LandingView.class);
        }
    }
}
