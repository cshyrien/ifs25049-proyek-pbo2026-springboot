package org.delcom.ifs25049springbootdietworkouttracker.framework.view;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.User;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.ValidationException;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IUserRepository;
import org.delcom.ifs25049springbootdietworkouttracker.framework.auth.AuthSession;
import org.delcom.ifs25049springbootdietworkouttracker.usecase.AuthUseCase;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

@Route("register")
@PageTitle("Registrasi — GoGoals")
public class RegisterView extends VerticalLayout {

    public RegisterView(AuthUseCase authUseCase, IUserRepository userRepository) {
        if (AuthSession.currentUser(userRepository).isPresent()) {
            UI.getCurrent().navigate(LandingView.class);
            return;
        }

        setSizeFull();
        setJustifyContentMode(JustifyContentMode.CENTER);
        setAlignItems(Alignment.CENTER);
        addClassName("dw-auth-page");
        injectStyles();

        getStyle()
                .set("background", "linear-gradient(180deg, #B8E1FF 0%, #DCF0FF 45%, #F4FAFF 100%)")
                .set("position", "relative")
                .set("overflow", "hidden")
                .set("padding", "1.5rem");

        add(
                cloud("250px", "80px", "6%", "6%", "gg-drift-slow 9s ease-in-out infinite"),
                cloud("210px", "70px", "14%", "74%", "gg-drift-fast 7s ease-in-out infinite"),
                cloud("290px", "90px", "76%", "4%", "gg-drift-fast 10s ease-in-out infinite"),
                cloud("240px", "78px", "78%", "70%", "gg-drift-slow 8s ease-in-out infinite"));

        Span badge = new Span("GoGoals ✨");
        badge.getStyle()
                .set("background", "linear-gradient(135deg, #0EA5E9 0%, #38BDF8 100%)")
                .set("color", "#FFFFFF")
                .set("font-weight", "800")
                .set("font-size", "0.92rem")
                .set("padding", "0.38rem 1.05rem")
                .set("border-radius", "999px")
                .set("border", "2px solid #FFFFFF")
                .set("box-shadow", "0 8px 18px rgba(14, 165, 233, 0.28)");

        Span mascot = new Span("☁️");
        mascot.getStyle()
                .set("font-size", "1.85rem")
                .set("animation", "gg-float 3s ease-in-out infinite");

        HorizontalLayout topHeader = new HorizontalLayout(badge, mascot);
        topHeader.setAlignItems(Alignment.CENTER);
        topHeader.setSpacing(false);
        topHeader.getStyle().set("gap", "0.5rem");

        TextField fullName = new TextField("Nama Lengkap");
        fullName.setPlaceholder("Masukkan nama lengkapmu...");
        fullName.addClassName("gg-fluffy-field");

        TextField username = new TextField("Username");
        username.setPlaceholder("Buat username unik...");
        username.addClassName("gg-fluffy-field");

        PasswordField password = new PasswordField("Password");
        password.setPlaceholder("Buat password...");
        password.addClassName("gg-fluffy-field");

        fullName.setWidthFull();
        username.setWidthFull();
        password.setWidthFull();
        fullName.setValueChangeMode(ValueChangeMode.EAGER);
        username.setValueChangeMode(ValueChangeMode.EAGER);
        password.setValueChangeMode(ValueChangeMode.EAGER);

        ProgressBar loadingBar = new ProgressBar();
        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.setWidthFull();

        Button registerButton = new Button("Daftar & Mulai GoGoals 🚀");
        registerButton.addClassName("gg-fluffy-btn");

        Runnable submit = () -> {
            loadingBar.setVisible(true);
            registerButton.setEnabled(false);
            try {
                User user = authUseCase.register(username.getValue(), password.getValue(), fullName.getValue());
                AuthSession.login(user);
                UI.getCurrent().navigate(LandingView.class);
            } catch (ValidationException ex) {
                loadingBar.setVisible(false);
                registerButton.setEnabled(true);
                Notification n = Notification.show(ex.getMessage(), 4000, Notification.Position.BOTTOM_START);
                n.addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        };

        registerButton.addClickListener(event -> submit.run());
        registerButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        registerButton.setWidthFull();
        registerButton.getStyle()
                .set("margin-top", "0.85rem")
                .set("cursor", "pointer")
                .set("border-radius", "999px")
                .set("font-weight", "800")
                .set("padding", "0.82rem 1.2rem")
                .set("border", "2px solid rgba(255,255,255,0.85)")
                .set("background", "linear-gradient(135deg, #0284C7 0%, #38BDF8 100%)")
                .set("box-shadow", "0 12px 24px rgba(2, 132, 199, 0.30)");

        fullName.addKeyUpListener(Key.ENTER, event -> submit.run());
        username.addKeyUpListener(Key.ENTER, event -> submit.run());
        password.addKeyUpListener(Key.ENTER, event -> submit.run());

        H1 title = new H1("Buat Akun GoGoals");
        title.getStyle().set("margin", "0").set("font-size", "1.55rem").set("font-weight", "800").set("color", "#0F172A");

        Paragraph subtitle = new Paragraph("Mulai perjalanan sehat, workout, dan clean eating kamu hari ini.");
        subtitle.getStyle().set("margin", "0.15rem 0 0.45rem 0").set("color", "#475569").set("font-size", "0.9rem");

        RouterLink loginLink = new RouterLink("Sudah punya akun? Masuk di sini ✨", LoginView.class);
        loginLink.getStyle().set("align-self", "center").set("margin-top", "0.5rem").set("font-size", "0.89rem").set("font-weight", "700").set("color", "#0284C7");

        VerticalLayout form = new VerticalLayout(topHeader, title, subtitle, fullName, username, password, loadingBar, registerButton, loginLink);
        form.setPadding(false);
        form.setSpacing(false);
        form.setWidthFull();
        form.getStyle().set("gap", "0.45rem");

        Div card = new Div(form);
        card.addClassName("dw-auth-card");
        card.getStyle()
                .set("position", "relative")
                .set("z-index", "10")
                .set("width", "100%")
                .set("max-width", "445px")
                .set("padding", "2.1rem")
                .set("border-radius", "36px")
                .set("background", "rgba(255, 255, 255, 0.92)")
                .set("backdrop-filter", "blur(18px)")
                .set("border", "3px solid #FFFFFF")
                .set("box-shadow", "0 24px 55px rgba(14, 116, 144, 0.16)");

        card.getElement().setAttribute("role", "main");
        add(card);
    }

    private Div cloud(String w, String h, String top, String left, String anim) {
        Div c = new Div();
        c.getStyle()
                .set("position", "absolute")
                .set("width", w).set("height", h).set("top", top).set("left", left)
                .set("background", "rgba(255, 255, 255, 0.88)")
                .set("border-radius", "999px")
                .set("box-shadow", "0 12px 28px rgba(14, 165, 233, 0.12)")
                .set("animation", anim)
                .set("pointer-events", "none");
        return c;
    }

    private void injectStyles() {
        getElement().executeJs(
                "if (!document.getElementById('gg-cloud-styles')) {" +
                "  const s = document.createElement('style'); s.id = 'gg-cloud-styles';" +
                "  s.textContent = '@keyframes gg-float{0%,100%{transform:translateY(0)}50%{transform:translateY(-7px)}}' +" +
                "    '@keyframes gg-drift-slow{0%,100%{transform:translate(0,0)}50%{transform:translate(16px,-8px)}}' +" +
                "    '@keyframes gg-drift-fast{0%,100%{transform:translate(0,0)}50%{transform:translate(-18px,-6px)}}' +" +
                "    '.gg-fluffy-field::part(input-field){border-radius:18px;background:#F8FCFF;border:2px solid #D8EEFF;padding:0.25rem 0.65rem}' +" +
                "    '.gg-fluffy-btn:hover{transform:translateY(-2px)}';" +
                "  document.head.appendChild(s);" +
                "}");
    }
}
