package org.delcom.ifs25049springbootdietworkouttracker.framework.view;

import java.util.Optional;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.User;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IUserRepository;
import org.delcom.ifs25049springbootdietworkouttracker.framework.auth.AuthSession;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasElement;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Footer;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Main;
import com.vaadin.flow.component.html.Nav;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.HighlightActions;
import com.vaadin.flow.router.HighlightConditions;
import com.vaadin.flow.router.RouterLayout;
import com.vaadin.flow.router.RouterLink;

/**
 * Kerangka halaman GoGoals: header dengan navigasi tiga tracker, area konten (main), dan footer.
 * Seluruh halaman dalam MainLayout mewajibkan login; pengunjung anonim dialihkan ke /login.
 */
public class MainLayout extends Div implements RouterLayout, BeforeEnterObserver {
    private static final String AVATAR_CLASS = "dw-avatar";
    private static final String AVATAR_INITIAL_CLASS = "dw-avatar--initial";

    private final IUserRepository userRepository;
    private final Header header = new Header();
    private final Main main = new Main();

    public MainLayout(IUserRepository userRepository) {
        this.userRepository = userRepository;
        addClassName("dw-shell");
        header.addClassName("dw-header");
        main.addClassName("dw-main");

        Footer footer = new Footer();
        footer.addClassName("dw-footer");
        footer.add(new Span("GoGoals — Go Get Your Body Goals! Angka kalori adalah perkiraan, bukan saran medis."));
        add(header, main, footer);

        applyFluffyTheme();
    }

    /** Memberikan nuansa puffy/fluffy cloud pada seluruh kartu, stat, dan input field di dashboard. */
    private void applyFluffyTheme() {
        getElement().executeJs(
                "if (!document.getElementById('gg-dashboard-fluffy')) {" +
                "  const style = document.createElement('style');" +
                "  style.id = 'gg-dashboard-fluffy';" +
                "  style.textContent = `" +
                "    .dw-shell {" +
                "      background: linear-gradient(180deg, #EAF6FF 0%, #F6FBFF 35%, #FFFFFF 100%) !important;" +
                "    }" +
                "    .dw-card {" +
                "      border-radius: 28px !important;" +
                "      background: linear-gradient(180deg, #FFFFFF 0%, #FAFDFF 100%) !important;" +
                "      border: 2px solid #FFFFFF !important;" +
                "      box-shadow: 0 14px 34px rgba(14, 116, 144, 0.08), 0 4px 12px rgba(56, 189, 248, 0.08), inset 0 -4px 10px rgba(186, 230, 253, 0.25) !important;" +
                "      padding: 1.4rem 1.5rem !important;" +
                "    }" +
                "    .dw-stat {" +
                "      border-radius: 26px !important;" +
                "      border: 2.5px solid #FFFFFF !important;" +
                "      box-shadow: 0 12px 26px rgba(14, 116, 144, 0.08), inset 0 -5px 12px rgba(255, 255, 255, 0.65) !important;" +
                "      transition: transform 0.2s ease !important;" +
                "    }" +
                "    .dw-stat:hover {" +
                "      transform: translateY(-3px);" +
                "    }" +
                "    a, a:hover, a:focus, .dw-btn, .dw-btn:hover, .dw-nav-link, .dw-nav-link:hover, .dw-brand, .dw-brand:hover, .dw-text-link, .dw-text-link:hover {" +
                "      text-decoration: none !important;" +
                "    }" +
                "    .dw-btn, .dw-btn-small, .dw-chip {" +
                "      border-radius: 999px !important;" +
                "    }" +
                "    .dw-btn {" +
                "      background-color: #0369A1 !important;" +
                "      color: #FFFFFF !important;" +
                "    }" +
                "    .dw-btn--ghost {" +
                "      background-color: #E0F2FE !important;" +
                "      color: #0369A1 !important;" +
                "    }" +
                "    .dw-chip {" +
                "      color: #0F172A !important;" +
                "      font-weight: 600 !important;" +
                "    }" +
                "    vaadin-text-field::part(input-field), vaadin-combo-box::part(input-field) {" +
                "      border-radius: 16px !important;" +
                "      background: #F4FAFF !important;" +
                "      border: 1.5px solid #D4ECFF !important;" +
                "      box-shadow: inset 0 2px 5px rgba(14, 165, 233, 0.06) !important;" +
                "    }" +
                "  `;" +
                "  document.head.appendChild(style);" +
                "}");
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        Optional<User> user = AuthSession.currentUser(userRepository);
        if (user.isEmpty()) {
            event.forwardTo(LoginView.class);
            return;
        }
        rebuildHeader(user.get());
    }

    @Override
    public void showRouterLayoutContent(HasElement content) {
        main.getElement().removeAllChildren();
        if (content != null) {
            main.getElement().appendChild(content.getElement());
        }
    }

    private void rebuildHeader(User user) {
        header.removeAll();
        Div inner = new Div();
        inner.addClassName("dw-header-inner");

        RouterLink brand = new RouterLink("GoGoals", LandingView.class);
        brand.addClassName("dw-brand");
        brand.getStyle().set("font-weight", "800").set("letter-spacing", "-0.02em");
        inner.add(brand);

        Nav nav = new Nav();
        nav.addClassName("dw-nav");
        nav.getElement().setAttribute("aria-label", "Navigasi utama");
        nav.add(
                navLink("Beranda", LandingView.class),
                navLink("Workout", WorkoutView.class),
                navLink("Lari & Jalan", ActivityView.class),
                navLink("Diet", DietView.class));
        inner.add(nav);
        inner.add(userArea(user));

        header.add(inner);
    }

    private Div userArea(User user) {
        Div area = new Div();
        area.addClassName("dw-header-actions");
        area.add(link("Target", GoalsView.class, "dw-text-link"));
        if (user.isAdmin()) {
            area.add(link("Pengguna", UsersView.class, "dw-text-link"));
        }

        RouterLink profile = new RouterLink();
        profile.setRoute(ProfileView.class);
        profile.addClassName("dw-avatar-link");
        profile.getElement().setAttribute("aria-label", "Profil " + user.getFullName());
        String initial = user.getFullName().isBlank() ? "?" : user.getFullName().substring(0, 1).toUpperCase();
        if (user.getPhotoPath() != null && !user.getPhotoPath().isBlank()) {
            Image photo = new Image("/uploads/" + user.getPhotoPath(), "");
            photo.addClassName(AVATAR_CLASS);
            photo.getElement().addEventListener("error", event -> {
                profile.removeAll();
                Span fallbackAvatar = new Span(initial);
                fallbackAvatar.addClassNames(AVATAR_CLASS, AVATAR_INITIAL_CLASS);
                profile.add(fallbackAvatar);
            });
            profile.add(photo);
        } else {
            Span avatar = new Span(initial);
            avatar.addClassNames(AVATAR_CLASS, AVATAR_INITIAL_CLASS);
            profile.add(avatar);
        }
        area.add(profile);

        Button logout = new Button("Keluar", event -> {
            AuthSession.logout();
            UI.getCurrent().getPage().setLocation("/login");
        });
        logout.addClassName("dw-logout");
        area.add(logout);
        return area;
    }

    private RouterLink navLink(String text, Class<? extends Component> target) {
        RouterLink link = new RouterLink(text, target);
        link.addClassName("dw-nav-link");
        link.setHighlightCondition(HighlightConditions.sameLocation());
        link.setHighlightAction(HighlightActions.toggleClassName("dw-active"));
        return link;
    }

    private RouterLink link(String text, Class<? extends Component> target, String classes) {
        RouterLink link = new RouterLink(text, target);
        link.addClassNames(classes.split(" "));
        return link;
    }
}
