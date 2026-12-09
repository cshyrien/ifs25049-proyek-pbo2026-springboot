package org.delcom.ifs25049springbootdietworkouttracker.framework.view;

import org.delcom.ifs25049springbootdietworkouttracker.domain.entity.User;
import org.delcom.ifs25049springbootdietworkouttracker.domain.exception.ValidationException;
import org.delcom.ifs25049springbootdietworkouttracker.domain.repository.IUserRepository;
import org.delcom.ifs25049springbootdietworkouttracker.framework.auth.AuthSession;
import org.delcom.ifs25049springbootdietworkouttracker.usecase.AuthUseCase;

import com.vaadin.flow.component.Html;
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

@Route("login")
@PageTitle("Masuk — GoGoals")
public class LoginView extends VerticalLayout {

    public LoginView(AuthUseCase authUseCase, IUserRepository userRepository) {
        if (AuthSession.currentUser(userRepository).isPresent()) {
            UI.getCurrent().navigate(LandingView.class);
            return;
        }

        setSizeFull();
        setJustifyContentMode(JustifyContentMode.CENTER);
        setAlignItems(Alignment.CENTER);
        addClassName("dw-auth-page");

        injectCloudAnimations();

        // Latar belakang gradasi langit cerah pastel
        getStyle()
                .set("background", "linear-gradient(180deg, #B8E1FF 0%, #DCF0FF 45%, #F4FAFF 100%)")
                .set("position", "relative")
                .set("overflow", "hidden")
                .set("padding", "1.5rem");

        // Awan dekorasi latar belakang
        add(
                createFluffyCloud("240px", "80px", "6%", "4%", "gg-drift-slow 9s ease-in-out infinite"),
                createFluffyCloud("210px", "70px", "10%", "76%", "gg-drift-fast 7s ease-in-out infinite"),
                createFluffyCloud("290px", "90px", "78%", "3%", "gg-drift-fast 10s ease-in-out infinite"),
                createFluffyCloud("250px", "80px", "80%", "72%", "gg-drift-slow 8s ease-in-out infinite"));

        // Adegan interaktif di belakang kartu login: kiri (orang workout di awan) & kanan (clean eating di awan)
        add(createInteractiveSkyScene());

        // Header atas: badge GoGoals + ikon awan membal
        Span brandBadge = new Span("GoGoals ✨");
        brandBadge.getStyle()
                .set("display", "inline-block")
                .set("background", "linear-gradient(135deg, #0EA5E9 0%, #38BDF8 100%)")
                .set("color", "#FFFFFF")
                .set("font-weight", "800")
                .set("font-size", "0.92rem")
                .set("letter-spacing", "0.02em")
                .set("padding", "0.38rem 1.05rem")
                .set("border-radius", "999px")
                .set("border", "2px solid #FFFFFF")
                .set("box-shadow", "0 8px 18px rgba(14, 165, 233, 0.28)");

        Span cloudMascot = new Span("☁️");
        cloudMascot.getStyle()
                .set("font-size", "1.85rem")
                .set("display", "inline-block")
                .set("animation", "gg-float 3s ease-in-out infinite")
                .set("filter", "drop-shadow(0 6px 10px rgba(14, 165, 233, 0.25))");

        HorizontalLayout topHeader = new HorizontalLayout(brandBadge, cloudMascot);
        topHeader.setAlignItems(Alignment.CENTER);
        topHeader.setSpacing(false);
        topHeader.getStyle().set("gap", "0.5rem");

        // Ilustrasi SVG animasi ringkas di dalam kartu
        Div wellnessShowcase = createWellnessAnimationBanner();

        H1 title = new H1("Go Get Your Body Goals!");
        title.getStyle()
                .set("margin", "0")
                .set("font-size", "1.58rem")
                .set("font-weight", "800")
                .set("color", "#0F172A")
                .set("line-height", "1.25");

        Paragraph subtitle = new Paragraph("Masuk ke akun GoGoals untuk memantau diet, workout, dan aktivitas harianmu.");
        subtitle.getStyle()
                .set("margin", "0.15rem 0 0.5rem 0")
                .set("color", "#475569")
                .set("font-size", "0.9rem")
                .set("line-height", "1.45");

        HorizontalLayout featurePills = new HorizontalLayout(
                cloudyPill("🥗 Diet Tracker"),
                cloudyPill("💪 Workout"),
                cloudyPill("👟 Lari & Jalan"));
        featurePills.setSpacing(false);
        featurePills.getStyle()
                .set("gap", "0.45rem")
                .set("flex-wrap", "wrap")
                .set("margin-bottom", "0.55rem");

        TextField username = new TextField("Username");
        username.setPlaceholder("Ketik username kamu...");
        username.addClassName("gg-fluffy-field");
        PasswordField password = new PasswordField("Password");
        password.setPlaceholder("Ketik password kamu...");
        password.addClassName("gg-fluffy-field");

        setInnerInputId(username, "login-username");
        setInnerInputId(password, "login-password");
        username.setWidthFull();
        password.setWidthFull();
        username.setValueChangeMode(ValueChangeMode.EAGER);
        password.setValueChangeMode(ValueChangeMode.EAGER);

        ProgressBar loadingBar = new ProgressBar();
        loadingBar.setIndeterminate(true);
        loadingBar.setVisible(false);
        loadingBar.setWidthFull();

        Button loginButton = new Button("Masuk ke GoGoals 🚀");
        loginButton.setId("login-submit");
        loginButton.addClassName("gg-fluffy-btn");

        Runnable submit = () -> {
            loadingBar.setVisible(true);
            loginButton.setEnabled(false);
            try {
                User user = authUseCase.login(username.getValue(), password.getValue());
                AuthSession.login(user);
                UI.getCurrent().navigate(LandingView.class);
            } catch (ValidationException ex) {
                loadingBar.setVisible(false);
                loginButton.setEnabled(true);
                Notification n = Notification.show(ex.getMessage(), 4000, Notification.Position.BOTTOM_START);
                n.addThemeVariants(NotificationVariant.LUMO_ERROR);
            }
        };

        loginButton.addClickListener(event -> submit.run());
        loginButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        loginButton.setWidthFull();
        loginButton.getStyle()
                .set("margin-top", "0.85rem")
                .set("cursor", "pointer")
                .set("border-radius", "999px")
                .set("font-weight", "800")
                .set("font-size", "0.96rem")
                .set("padding", "0.82rem 1.2rem")
                .set("border", "2px solid rgba(255,255,255,0.85)")
                .set("background", "linear-gradient(135deg, #0284C7 0%, #38BDF8 100%)")
                .set("box-shadow", "0 12px 24px rgba(2, 132, 199, 0.30), inset 0 2px 4px rgba(255,255,255,0.45)")
                .set("transition", "transform 0.2s ease, box-shadow 0.2s ease");
        username.addKeyUpListener(Key.ENTER, event -> submit.run());
        password.addKeyUpListener(Key.ENTER, event -> submit.run());

        RouterLink registerLink = new RouterLink("Belum punya akun? Daftar sekarang ✨", RegisterView.class);
        registerLink.getStyle()
                .set("align-self", "center")
                .set("text-align", "center")
                .set("margin-top", "0.5rem")
                .set("font-size", "0.89rem")
                .set("font-weight", "700")
                .set("color", "#0284C7")
                .set("cursor", "pointer");

        VerticalLayout form = new VerticalLayout(
                topHeader,
                wellnessShowcase,
                title,
                subtitle,
                featurePills,
                username,
                password,
                loadingBar,
                loginButton,
                registerLink);
        form.setPadding(false);
        form.setSpacing(false);
        form.setWidthFull();
        form.getStyle().set("gap", "0.45rem");
        username.getStyle().set("margin", "0");
        password.getStyle().set("margin", "0");

        // Kartu utama bergaya fluffy cloud empuk (berada di depan background)
        Div card = new Div(form);
        card.addClassName("dw-auth-card");
        card.getStyle()
                .set("position", "relative")
                .set("z-index", "10")
                .set("width", "100%")
                .set("max-width", "445px")
                .set("padding", "2.1rem 2.1rem")
                .set("border-radius", "36px")
                .set("background", "linear-gradient(180deg, rgba(255, 255, 255, 0.94) 0%, rgba(248, 252, 255, 0.88) 100%)")
                .set("backdrop-filter", "blur(18px)")
                .set("-webkit-backdrop-filter", "blur(18px)")
                .set("border", "3px solid #FFFFFF")
                .set("box-shadow", "0 24px 55px rgba(14, 116, 144, 0.16), 0 8px 20px rgba(56, 189, 248, 0.14), inset 0 -6px 14px rgba(186, 230, 253, 0.35)");

        card.getElement().setAttribute("role", "main");
        add(card);
    }

    /**
     * Latar belakang interaktif di belakang/samping kartu login:
     * Kiri: karakter workout jumping jacks & dumbbell di atas awan.
     * Kanan: karakter & menu clean eating (telur rebus, alpukat, salad) di atas awan.
     * Keduanya merespons gerakan kursor (parallax) dan bisa diklik untuk memunculkan tips sehat.
     */
    private Div createInteractiveSkyScene() {
        String sceneHtml =
                "<div id='gg-sky-scene' style='position:absolute;inset:0;z-index:2;pointer-events:none;overflow:hidden;'>" +

                // ================= SISI KIRI: AWAN WORKOUT INTERAKTIF =================
                "<div class='gg-sky-actor gg-actor-left' onclick=\"this.classList.toggle('gg-tip-open')\" " +
                "title='Klik untuk tips workout!' " +
                "style='position:absolute;left:4%;top:28%;width:250px;pointer-events:auto;cursor:pointer;" +
                "animation:gg-drift-slow 7s ease-in-out infinite;transition:transform 0.25s ease;'>" +

                "  <div class='gg-speech-bubble' style='background:#FFFFFF;border:2px solid #BAE6FD;border-radius:18px;" +
                "  padding:0.55rem 0.85rem;font-size:0.78rem;font-weight:700;color:#0369A1;margin-bottom:6px;" +
                "  box-shadow:0 10px 22px rgba(14,165,233,0.16);text-align:center;'>" +
                "    💪 Yuk Jumping Jacks 50x & Push Up hari ini!" +
                "  </div>" +

                "  <svg viewBox='0 0 260 220' width='250' height='210' style='overflow:visible;'>" +
                "    <!-- Awan Tempat Berpijak -->" +
                "    <g style='filter:drop-shadow(0 12px 18px rgba(14,165,233,0.18));'>" +
                "      <ellipse cx='130' cy='175' rx='105' ry='32' fill='#FFFFFF'/>" +
                "      <circle cx='75' cy='158' r='34' fill='#FFFFFF'/>" +
                "      <circle cx='130' cy='150' r='44' fill='#FFFFFF'/>" +
                "      <circle cx='182' cy='160' r='32' fill='#FFFFFF'/>" +
                "    </g>" +
                "    <!-- Karakter Imut Sedang Workout -->" +
                "    <g style='animation:gg-workout-jump 1.6s ease-in-out infinite;transform-origin:130px 145px;'>" +
                "      <!-- Kaki -->" +
                "      <path d='M116 125 L102 152' stroke='#0284C7' stroke-width='9' stroke-linecap='round'/>" +
                "      <path d='M144 125 L158 152' stroke='#0284C7' stroke-width='9' stroke-linecap='round'/>" +
                "      <!-- Sepatu -->" +
                "      <ellipse cx='98' cy='154' rx='9' ry='5' fill='#38BDF8'/>" +
                "      <ellipse cx='162' cy='154' rx='9' ry='5' fill='#38BDF8'/>" +
                "      <!-- Badan Kaos Sport -->" +
                "      <rect x='110' y='84' width='40' height='46' rx='18' fill='#38BDF8'/>" +
                "      <circle cx='130' cy='104' r='7' fill='#E0F2FE'/>" +
                "      <!-- Lengan Mengangkat Dumbbell -->" +
                "      <g style='animation:gg-arm-lift 1.6s ease-in-out infinite;transform-origin:130px 92px;'>" +
                "        <path d='M112 92 L86 72' stroke='#FDBA74' stroke-width='8' stroke-linecap='round'/>" +
                "        <path d='M148 92 L174 72' stroke='#FDBA74' stroke-width='8' stroke-linecap='round'/>" +
                "        <!-- Dumbbell -->" +
                "        <rect x='72' y='66' width='116' height='5' rx='2.5' fill='#475569'/>" +
                "        <rect x='68' y='57' width='8' height='23' rx='4' fill='#0284C7'/>" +
                "        <rect x='184' y='57' width='8' height='23' rx='4' fill='#0284C7'/>" +
                "      </g>" +
                "      <!-- Kepala & Ekspresi Ceria -->" +
                "      <circle cx='130' cy='64' r='22' fill='#FED7AA'/>" +
                "      <path d='M110 58 C112 40, 148 40, 150 58 Z' fill='#1E293B'/>" +
                "      <!-- Headband Sport -->" +
                "      <rect x='109' y='53' width='42' height='5' rx='2.5' fill='#F43F5E'/>" +
                "      <circle cx='123' cy='65' r='2.3' fill='#0F172A'/>" +
                "      <circle cx='137' cy='65' r='2.3' fill='#0F172A'/>" +
                "      <circle cx='117' cy='69' r='3' fill='#FDA4AF' opacity='0.75'/>" +
                "      <circle cx='143' cy='69' r='3' fill='#FDA4AF' opacity='0.75'/>" +
                "      <path d='M125 71 Q130 76 135 71' fill='none' stroke='#0F172A' stroke-width='2.2' stroke-linecap='round'/>" +
                "    </g>" +
                "  </svg>" +
                "</div>" +

                // ================= SISI KANAN: AWAN MENU CLEAN EATING INTERAKTIF =================
                "<div class='gg-sky-actor gg-actor-right' onclick=\"this.classList.toggle('gg-tip-open')\" " +
                "title='Klik untuk tips clean eating!' " +
                "style='position:absolute;right:4%;top:28%;width:260px;pointer-events:auto;cursor:pointer;" +
                "animation:gg-drift-fast 8s ease-in-out infinite;transition:transform 0.25s ease;'>" +

                "  <div class='gg-speech-bubble' style='background:#FFFFFF;border:2px solid #BBF7D0;border-radius:18px;" +
                "  padding:0.55rem 0.85rem;font-size:0.78rem;font-weight:700;color:#15803D;margin-bottom:6px;" +
                "  box-shadow:0 10px 22px rgba(34,197,94,0.15);text-align:center;'>" +
                "    🥗 Clean Eating: Telur Rebus, Alpukat & Sayur!" +
                "  </div>" +

                "  <svg viewBox='0 0 260 220' width='260' height='210' style='overflow:visible;'>" +
                "    <!-- Awan Tempat Menu Sehat -->" +
                "    <g style='filter:drop-shadow(0 12px 18px rgba(14,165,233,0.18));'>" +
                "      <ellipse cx='130' cy='175' rx='108' ry='32' fill='#FFFFFF'/>" +
                "      <circle cx='74' cy='158' r='34' fill='#FFFFFF'/>" +
                "      <circle cx='130' cy='148' r='45' fill='#FFFFFF'/>" +
                "      <circle cx='185' cy='160' r='33' fill='#FFFFFF'/>" +
                "    </g>" +
                "    <!-- Sajian Clean Eating Mengambang Lembut -->" +
                "    <g style='animation:gg-bowl-bob 2.6s ease-in-out infinite;'>" +
                "      <!-- Daun Selada & Brokoli Segar -->" +
                "      <circle cx='96' cy='112' r='22' fill='#4ADE80'/>" +
                "      <circle cx='116' cy='102' r='24' fill='#22C55E'/>" +
                "      <circle cx='144' cy='104' r='22' fill='#16A34A'/>" +
                "      <!-- Telur Rebus Sehat -->" +
                "      <ellipse cx='106' cy='118' rx='16' ry='12' fill='#FFFFFF' stroke='#E2E8F0' stroke-width='1.5'/>" +
                "      <circle cx='106' cy='118' r='6.5' fill='#FACC15'/>" +
                "      <!-- Potongan Alpukat -->" +
                "      <ellipse cx='154' cy='116' rx='17' ry='12' fill='#86EFAC' stroke='#15803D' stroke-width='2'/>" +
                "      <circle cx='154' cy='116' r='5.5' fill='#92400E'/>" +
                "      <!-- Tomat Cherry -->" +
                "      <circle cx='130' cy='114' r='7' fill='#FB7185'/>" +
                "      <!-- Mangkuk Salad Pastel -->" +
                "      <path d='M74 122 H186 C186 150, 162 162, 130 162 C98 162, 74 150, 74 122 Z' fill='#38BDF8'/>" +
                "      <path d='M80 126 H180' stroke='#BAE6FD' stroke-width='3' stroke-linecap='round'/>" +
                "      <!-- Wajah Imut di Mangkuk -->" +
                "      <circle cx='118' cy='140' r='2.5' fill='#FFFFFF'/>" +
                "      <circle cx='142' cy='140' r='2.5' fill='#FFFFFF'/>" +
                "      <path d='M125 144 Q130 149 135 144' fill='none' stroke='#FFFFFF' stroke-width='2.3' stroke-linecap='round'/>" +
                "      <!-- Botol Air Mineral di Samping -->" +
                "      <rect x='192' y='112' width='22' height='44' rx='8' fill='#E0F2FE' stroke='#38BDF8' stroke-width='2'/>" +
                "      <rect x='197' y='105' width='12' height='7' rx='2' fill='#0284C7'/>" +
                "    </g>" +
                "  </svg>" +
                "</div>" +

                "</div>";

        Div scene = new Div(new Html(sceneHtml));
        scene.getStyle()
                .set("position", "absolute")
                .set("inset", "0")
                .set("pointer-events", "none");
        return scene;
    }

    /** Banner SVG animasi ringkas di dalam kartu login. */
    private Div createWellnessAnimationBanner() {
        String svgMarkup =
                "<div style='display:flex;align-items:center;justify-content:space-around;width:100%;" +
                "background:linear-gradient(135deg,#E0F2FE 0%,#F0FDF4 50%,#FFF7ED 100%);" +
                "border:2px solid #FFFFFF;border-radius:24px;padding:0.55rem 0.75rem;margin:0.2rem 0;" +
                "box-shadow:inset 0 2px 8px rgba(14,165,233,0.08),0 6px 14px rgba(186,230,253,0.3);'>" +

                "<div style='display:flex;flex-direction:column;align-items:center;gap:2px;'>" +
                "<svg width='40' height='40' viewBox='0 0 64 64' style='animation:gg-bowl-bob 2.8s ease-in-out infinite;'>" +
                "  <circle cx='32' cy='32' r='28' fill='#DCFCE7'/>" +
                "  <path d='M22 28 C18 18, 28 14, 32 24 C36 14, 46 18, 42 28 Z' fill='#22C55E'/>" +
                "  <circle cx='25' cy='27' r='4.5' fill='#FB7185'/>" +
                "  <circle cx='39' cy='27' r='4.5' fill='#FBBF24'/>" +
                "  <path d='M16 30 H48 C48 42, 40 48, 32 48 C24 48, 16 42, 16 30 Z' fill='#38BDF8'/>" +
                "</svg>" +
                "<span style='font-size:0.66rem;font-weight:700;color:#15803D;'>Clean Eating</span>" +
                "</div>" +

                "<div style='display:flex;flex-direction:column;align-items:center;gap:2px;'>" +
                "<svg width='40' height='40' viewBox='0 0 64 64' style='animation:gg-dumbbell-swing 2.4s ease-in-out infinite;'>" +
                "  <circle cx='32' cy='32' r='28' fill='#E0F2FE'/>" +
                "  <rect x='19' y='29' width='26' height='6' rx='3' fill='#64748B'/>" +
                "  <rect x='14' y='21' width='6' height='22' rx='3' fill='#0284C7'/>" +
                "  <rect x='9' y='24' width='4.5' height='16' rx='2.25' fill='#38BDF8'/>" +
                "  <rect x='44' y='21' width='6' height='22' rx='3' fill='#0284C7'/>" +
                "  <rect x='50.5' y='24' width='4.5' height='16' rx='2.25' fill='#38BDF8'/>" +
                "</svg>" +
                "<span style='font-size:0.66rem;font-weight:700;color:#0369A1;'>Workout</span>" +
                "</div>" +

                "<div style='display:flex;flex-direction:column;align-items:center;gap:2px;'>" +
                "<svg width='40' height='40' viewBox='0 0 64 64' style='animation:gg-heart-pulse 1.8s ease-in-out infinite;'>" +
                "  <circle cx='32' cy='32' r='28' fill='#FFE4E6'/>" +
                "  <path d='M32 46 C32 46 16 35 16 24.5 C16 19.5 20 16 24.5 16 C27.8 16 30.6 17.8 32 20.5 C33.4 17.8 36.2 16 39.5 16 C44 16 48 19.5 48 24.5 C48 35 32 46 32 46 Z' fill='#F43F5E'/>" +
                "  <polyline points='21,29 27,29 30,23 34,35 37,29 43,29' fill='none' stroke='#FFFFFF' stroke-width='2.6' stroke-linecap='round' stroke-linejoin='round'/>" +
                "</svg>" +
                "<span style='font-size:0.66rem;font-weight:700;color:#BE123C;'>Cardio & Goals</span>" +
                "</div>" +

                "</div>";

        Html banner = new Html(svgMarkup);
        Div wrapper = new Div(banner);
        wrapper.setWidthFull();
        return wrapper;
    }

    /** Membuat gumpalan awan fluffy bertumpuk (3 bulatan awan menyatu). */
    private Div createFluffyCloud(String width, String height, String top, String left, String animation) {
        Div wrapper = new Div();
        wrapper.getStyle()
                .set("position", "absolute")
                .set("width", width)
                .set("height", height)
                .set("top", top)
                .set("left", left)
                .set("animation", animation)
                .set("pointer-events", "none");

        Div base = new Div();
        base.getStyle()
                .set("position", "absolute")
                .set("bottom", "0")
                .set("left", "0")
                .set("width", "100%")
                .set("height", "62%")
                .set("background", "rgba(255, 255, 255, 0.88)")
                .set("border-radius", "999px")
                .set("box-shadow", "0 12px 28px rgba(14, 165, 233, 0.12), inset 0 -4px 10px rgba(186, 230, 253, 0.45)");

        Div puffLeft = new Div();
        puffLeft.getStyle()
                .set("position", "absolute")
                .set("bottom", "25%")
                .set("left", "14%")
                .set("width", "38%")
                .set("height", "72%")
                .set("background", "rgba(255, 255, 255, 0.92)")
                .set("border-radius", "50%");

        Div puffCenter = new Div();
        puffCenter.getStyle()
                .set("position", "absolute")
                .set("bottom", "30%")
                .set("left", "36%")
                .set("width", "44%")
                .set("height", "85%")
                .set("background", "rgba(255, 255, 255, 0.95)")
                .set("border-radius", "50%");

        wrapper.add(base, puffLeft, puffCenter);
        return wrapper;
    }

    private Span cloudyPill(String label) {
        Span pill = new Span(label);
        pill.getStyle()
                .set("background", "linear-gradient(180deg, #FFFFFF 0%, #F0F9FF 100%)")
                .set("color", "#0369A1")
                .set("border", "1.5px solid #BAE6FD")
                .set("font-size", "0.76rem")
                .set("font-weight", "700")
                .set("padding", "0.28rem 0.72rem")
                .set("border-radius", "999px")
                .set("box-shadow", "0 4px 10px rgba(14, 165, 233, 0.10), inset 0 -2px 4px rgba(186, 230, 253, 0.35)");
        return pill;
    }

    /** Menyuntikkan CSS animasi awan, karakter workout/diet, efek parallax interaktif, & fluffy input. */
    private void injectCloudAnimations() {
        getElement().executeJs(
                "if (!document.getElementById('gg-cloud-styles')) {" +
                "  const style = document.createElement('style');" +
                "  style.id = 'gg-cloud-styles';" +
                "  style.textContent = `" +
                "    @keyframes gg-float {" +
                "      0%, 100% { transform: translateY(0px) rotate(-3deg); }" +
                "      50% { transform: translateY(-7px) rotate(4deg); }" +
                "    }" +
                "    @keyframes gg-drift-slow {" +
                "      0%, 100% { transform: translate(0px, 0px); }" +
                "      50% { transform: translate(16px, -8px); }" +
                "    }" +
                "    @keyframes gg-drift-fast {" +
                "      0%, 100% { transform: translate(0px, 0px); }" +
                "      50% { transform: translate(-18px, -6px); }" +
                "    }" +
                "    @keyframes gg-workout-jump {" +
                "      0%, 100% { transform: translateY(0px) scaleY(1); }" +
                "      45% { transform: translateY(-10px) scaleY(1.03); }" +
                "      85% { transform: translateY(2px) scaleY(0.96); }" +
                "    }" +
                "    @keyframes gg-arm-lift {" +
                "      0%, 100% { transform: translateY(0px); }" +
                "      45% { transform: translateY(-8px); }" +
                "    }" +
                "    @keyframes gg-bowl-bob {" +
                "      0%, 100% { transform: translateY(0px); }" +
                "      50% { transform: translateY(-6px); }" +
                "    }" +
                "    @keyframes gg-dumbbell-swing {" +
                "      0%, 100% { transform: rotate(-10deg) translateY(0px); }" +
                "      50% { transform: rotate(10deg) translateY(-4px); }" +
                "    }" +
                "    @keyframes gg-heart-pulse {" +
                "      0%, 100% { transform: scale(1); }" +
                "      30% { transform: scale(1.13); }" +
                "      60% { transform: scale(0.97); }" +
                "    }" +
                "    .gg-sky-actor:hover { transform: scale(1.06) translateY(-4px) !important; }" +
                "    .gg-speech-bubble { transition: transform 0.25s ease, box-shadow 0.25s ease; }" +
                "    .gg-sky-actor:hover .gg-speech-bubble, .gg-tip-open .gg-speech-bubble {" +
                "      transform: scale(1.08) translateY(-3px);" +
                "      box-shadow: 0 14px 28px rgba(14, 165, 233, 0.26) !important;" +
                "    }" +
                "    @media (max-width: 980px) {" +
                "      .gg-sky-actor { opacity: 0.45; transform: scale(0.75); }" +
                "    }" +
                "    .gg-fluffy-field::part(input-field) {" +
                "      border-radius: 18px;" +
                "      background: #F8FCFF;" +
                "      border: 2px solid #D8EEFF;" +
                "      box-shadow: inset 0 2px 6px rgba(14, 165, 233, 0.07), 0 4px 12px rgba(186, 230, 253, 0.25);" +
                "      padding: 0.25rem 0.65rem;" +
                "      transition: all 0.2s ease;" +
                "    }" +
                "    .gg-fluffy-field[focused]::part(input-field) {" +
                "      background: #FFFFFF;" +
                "      border-color: #38BDF8;" +
                "      box-shadow: 0 0 0 4px rgba(56, 189, 248, 0.22), 0 8px 18px rgba(14, 165, 233, 0.14);" +
                "    }" +
                "    .gg-fluffy-btn:hover {" +
                "      transform: translateY(-2px) scale(1.01);" +
                "    }" +
                "  `;" +
                "  document.head.appendChild(style);" +
                "}" +
                "if (!window.__ggParallaxAttached) {" +
                "  window.__ggParallaxAttached = true;" +
                "  document.addEventListener('mousemove', (e) => {" +
                "    const x = (e.clientX / window.innerWidth - 0.5) * 22;" +
                "    const y = (e.clientY / window.innerHeight - 0.5) * 14;" +
                "    const left = document.querySelector('.gg-actor-left');" +
                "    const right = document.querySelector('.gg-actor-right');" +
                "    if (left) left.style.marginLeft = x + 'px';" +
                "    if (left) left.style.marginTop = y + 'px';" +
                "    if (right) right.style.marginRight = (-x) + 'px';" +
                "    if (right) right.style.marginTop = (-y) + 'px';" +
                "  });" +
                "}");
    }

    private void setInnerInputId(com.vaadin.flow.component.Component component, String id) {
        Runnable apply = () -> component.getElement().executeJs(
                "const applyId = () => {" +
                "  const input = this.inputElement || this.querySelector('input');" +
                "  if (input) {" +
                "    input.id = $0;" +
                "    const label = this.querySelector('label');" +
                "    if (label) label.setAttribute('for', $0);" +
                "    return true;" +
                "  }" +
                "  return false;" +
                "};" +
                "if (!applyId()) {" +
                "  if (this.updateComplete) { this.updateComplete.then(applyId); }" +
                "  const obs = new MutationObserver(() => { if (applyId()) obs.disconnect(); });" +
                "  obs.observe(this, { childList: true, subtree: true });" +
                "}", id);

        apply.run();
        component.addAttachListener(event -> apply.run());
    }
}
