package diadlo.ui;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.texture.GlTexture;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import diadlo.Diadlo;
import diadlo.renderengine.providers.GlState;
import diadlo.renderengine.render.Renderer2D;
import diadlo.utils.render.ColorUtil;
import diadlo.utils.render.math.animation.anim.util.Animation2;
import diadlo.utils.render.math.animation.anim.util.Easings;
import diadlo.utils.render.text.FontObject;
import diadlo.utils.render.text.FontRegistry;
import diadlo.utils.render.utils.SoundUtil;
import java.util.ArrayList;
import java.util.List;

@Environment(EnvType.CLIENT)
public class MainScreen extends Screen {
    private static boolean menuMusicStarted;
    private static final Identifier CLOUDS = Identifier.of("diadlo", "mainmenu/clouds.png");
    private static final Identifier SUNSET = Identifier.of("diadlo", "mainmenu/sunset.png");
    private static final Identifier EMBER = Identifier.of("diadlo", "mainmenu/ember.png");
    private final AccountSwitcherWindow accountSwitcher = new AccountSwitcherWindow();
    private final List<MenuButton> buttons = new ArrayList<>();
    private MainMenuPreferences prefs;
    private boolean accountsPage;
    private boolean draggingDim;
    private int pressedIndex = -1;
    private long telegramNoticeUntil;
    private float canvasWidth = 1280, canvasHeight = 720, uiScale = 1;
    private float accountX, accountY, accountW, accountH;
    private long clockSecond = -1;
    private String clock = "";

    public MainScreen() { super(Text.literal("Diadlo client")); }
    public static void registerEventHandler() {}
    public static void ensureMenuMusic() {
        if (!menuMusicStarted) {
            menuMusicStarted = true;
            Thread music = new Thread(() -> SoundUtil.playSound_mp3("music1", 0.04F, true), "Diadlo-MenuMusic");
            music.setDaemon(true);
            music.start();
        }
    }
    public static void stopMenuMusic() {
        menuMusicStarted = false;
        SoundUtil.stopCurrent();
    }
    public static void restartMenuMusic() { stopMenuMusic(); ensureMenuMusic(); }
    public static boolean isMenuMusicActive() { return menuMusicStarted; }

    @Override public void init() {
        super.init();
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.mouse != null) mc.mouse.unlockCursor();
        prefs = MainMenuPreferences.load();
        buttons.clear();
        buttons.add(new MenuButton("Онлайн игра", "", "x", FontRegistry.MON, false, false, true,
                () -> mc.setScreen(new net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen(this))));
        buttons.add(new MenuButton("Одиночная игра", "", "e", FontRegistry.MON, false, false, true,
                () -> mc.setScreen(new SelectWorldScreen(this))));
        buttons.add(new MenuButton("Аккаунты", "", "e", FontRegistry.MON, false, false, true, () -> accountsPage=true));
        buttons.add(new MenuButton("Выйти из игры", "", "A", FontRegistry.MON, false, false, true, mc::scheduleStop));
        pressedIndex = -1;
        accountsPage = false;
        draggingDim = false;
        ensureMenuMusic();
    }

    private static int rgba(int r, int g, int b, int a) { return ColorUtil.getColor(r, g, b, a); }
    private static boolean inside(float mx, float my, float x, float y, float w, float h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }
    private void label(Renderer2D r, float x, float y, float size, String text, int color) {
        r.text(FontRegistry.SF_MEDIUM, x, y, size*2, text, color, 0);
    }
    private void pill(Renderer2D r, float x, float y, float w, float h, String text, boolean hover, boolean active) {
        MainMenuControls.drawUtility(r,x,y,w,h,text,hover,active,prefs.style.ordinal());
    }
    private void renderDiadlo(Renderer2D r, int fbWidth, int fbHeight, MinecraftClient mc) {
        uiScale = Math.min(fbWidth / 1280F, fbHeight / 720F);
        canvasWidth = fbWidth / uiScale;
        canvasHeight = fbHeight / uiScale;
        float sw = canvasWidth, sh = canvasHeight;
        double[] gx = new double[1], gy = new double[1];
        GLFW.glfwGetCursorPos(mc.getWindow().getHandle(), gx, gy);
        float mx = (float)gx[0] * fbWidth / mc.getWindow().getWidth() / uiScale;
        float my = (float)gy[0] * fbHeight / mc.getWindow().getHeight() / uiScale;
        r.pushScale(uiScale, 0, 0);
        try {
        Identifier bg = switch (prefs.style) { case CLOUDS -> CLOUDS; case SUNSET -> SUNSET; case EMBER -> EMBER; };
        // Cover the viewport without stretching or changing the background aspect ratio.
        float bw = Math.max(sw, sh * 16F / 9F), bh = bw * 9F / 16F;
        r.drawImage(bg, (sw-bw)/2, (sh-bh)/2, bw, bh, -1, false, 0);
        r.rect(0, 0, sw, sh, rgba(3, 5, 14, (int)(prefs.dim * 255)));
        if (prefs.style != MainMenuPreferences.Style.CLOUDS) {
            r.gradient(0, 0, sw, sh, rgba(5, 5, 12, 125), rgba(5, 5, 12, 5), rgba(5, 5, 12, 15), rgba(5, 5, 12, 125));
        }
        if (accountsPage) { renderAccountsPage(r,mx,my,sw,sh); return; }
        String username = mc.getSession() == null ? "Player" : mc.getSession().getUsername();
        if (prefs.style == MainMenuPreferences.Style.CLOUDS) {
            // No edition or DEC caption. The D occupies the former caption area.
            r.text(FontRegistry.SF_BOLD, 60, 147, 156, "D", rgba(244, 245, 255, 230), 0);
            label(r, 60, 192, 24, "С возвращением, " + username + ".", rgba(237, 241, 252, 220));
            renderClock(r, sw);
        } else if (prefs.style == MainMenuPreferences.Style.SUNSET) {
            label(r, 56, 57, 14, "Diadlo client / Главная", rgba(255, 255, 255, 110));
            r.text(FontRegistry.SF_BOLD, 56, 102, 54, "С возвращением,", rgba(250,250,255,245), 0);
            label(r, 56, 138, 23, username, rgba(234, 229, 239, 215));

        } else {
            r.text(FontRegistry.SF_BOLD, 80, 242, 80, "Diadlo client", rgba(252, 241, 244, 250), -0.5F);
            label(r, 82, 280, 17, username + " · Minecraft 1.21.11", rgba(220, 207, 213, 175));
        }
        float bx = prefs.style == MainMenuPreferences.Style.SUNSET ? (sw-300)/2 : prefs.style == MainMenuPreferences.Style.EMBER ? 80 : 60;
        float by = prefs.style == MainMenuPreferences.Style.CLOUDS ? 245 : prefs.style == MainMenuPreferences.Style.SUNSET ? sh/2-117 : 340;
        for (int i=0; i<buttons.size(); i++) {
            MenuButton b = buttons.get(i);
            b.x=bx; b.y=by+i*62; b.w=300; b.h=48;
            boolean hover=inside(mx,my,b.x,b.y,b.w,b.h);
            b.hoverAnim.update(); b.hoverAnim.run(hover?1:0, .18, Easings.CUBIC_OUT);
            float t=b.hoverAnim.get();
            b.pressAnim.update(); b.pressAnim.run(pressedIndex==i?1:0, .1, Easings.CUBIC_OUT);
            MainMenuControls.drawAction(r,b.x,b.y,b.w,b.h,b.title,i==3?2:i==1?3:i==2?1:0,i==0,t,b.pressAnim.get(),prefs.style.ordinal());
        }
        pill(r,sw-218,sh-67,158,36,"Telegram",inside(mx,my,sw-218,sh-67,158,36),false);
        if (System.currentTimeMillis()<telegramNoticeUntil) {
            r.rect(sw-360,sh-112,300,32,8,rgba(10,14,24,235));
            label(r,sw-347,sh-91,14,"Ссылка на канал скоро появится",rgba(255,255,255,230));
        }
        renderStyles(r,mx,my,sw);
        } finally { r.popTransform(); }
    }
    private void renderClock(Renderer2D r,float sw) {
        long second=System.currentTimeMillis()/1000;
        if(second!=clockSecond){ clockSecond=second; clock=java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")); }
        r.textCenter(FontRegistry.SF_MEDIUM,sw/2,30,38,clock,rgba(245,247,255,230));
        r.rect(sw/2-188,43,376,42,21,rgba(17,30,55,100));
        r.rectOutline(sw/2-188,43,376,42,21,rgba(237,242,255,85),1);
        label(r,sw/2-170,71,22,"☼",rgba(255,247,226,240));
        r.circle(sw/2+160,64,9,0,1,0xffedf4ff);
        r.circle(sw/2+164,61,8,0,1,0xff243c5a);
        r.rect(sw/2-128,61,256,5,2.5F,rgba(160,183,224,70));
        float value=prefs.dim/.55F;
        r.rect(sw/2-128,61,256*value,5,2.5F,rgba(238,127,187,190));
        r.circle(sw/2-128+256*value,63.5F,12,0,1,rgba(242,139,196,255));
    }
    private void renderAccountsPage(Renderer2D r,float mx,float my,float sw,float sh) {
        r.rect(0,0,sw,sh,rgba(8,11,18,240));
        float left=(sw-760)/2;
        pill(r,left,48,124,40,"Назад",inside(mx,my,left,48,124,40),false);
        r.text(FontRegistry.SF_BOLD,left,149,64,"Аккаунты",rgba(246,247,251,250),0);
        label(r,left,184,15,"Выбери аккаунт или добавь новый",rgba(180,188,201,210));
        accountX=left;accountY=216;accountW=760;accountH=Math.max(220,sh-302);
        accountSwitcher.render(r,accountX,accountY,accountW,accountH,mx,my);
        label(r,left,sh-42,13,"ЛКМ — выбрать   ·   ПКМ — удалить",rgba(165,175,190,190));
    }
    private void renderStyles(Renderer2D r,float mx,float my,float sw) {
        float x=sw-374;
        r.rect(x,34,314,38,8,rgba(12,18,29,150));
        String[] names={"Облака","Закат","Diadlo"};
        for(int i=0;i<3;i++) {
            float sx=x+5+i*102;
            boolean active=prefs.style.ordinal()==i;
            boolean hover=inside(mx,my,sx,38,100,30);
            if(hover || active)r.rect(sx,38,100,30,5,rgba(232,237,246,active?26:14));
            if(active)r.rect(sx+20,67,60,1,rgba(242,243,250,175));
            r.textCenter(FontRegistry.SF_MEDIUM,sx+50,58,27,names[i],rgba(242,243,250,active?250:180));
        }
    }
    private float mouseX(double x) { return (float)x*client.getWindow().getFramebufferWidth()/client.getWindow().getScaledWidth()/uiScale; }
    private float mouseY(double y) { return (float)y*client.getWindow().getFramebufferHeight()/client.getWindow().getScaledHeight()/uiScale; }
    private void updateDim(float mx) { prefs.dim=.55F*Math.clamp((mx-(canvasWidth/2-128))/256,0F,1F); }
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.mouse != null && mc.mouse.isCursorLocked()) {
            mc.mouse.unlockCursor();
        }
        if (mc != null && mc.getWindow() != null) {
            long handle = mc.getWindow().getHandle();
            if (GLFW.glfwGetInputMode(handle, GLFW.GLFW_CURSOR) != GLFW.GLFW_CURSOR_NORMAL) {
                GLFW.glfwSetInputMode(handle, GLFW.GLFW_CURSOR, GLFW.GLFW_CURSOR_NORMAL);
            }
        }
        if (mc != null && mc.getWindow() != null && Diadlo.isModInitialized()) {
            int width = mc.getWindow().getFramebufferWidth();
            int height = mc.getWindow().getFramebufferHeight();
            if (width > 0 && height > 0) {
                GlState.Snapshot snapshot = GlState.push();
                Framebuffer mainFb = mc.getFramebuffer();
                int tempFbo = 0;

                try {
                    if (mainFb != null
                            && mainFb.getColorAttachment() instanceof GlTexture glColor) {
                        tempFbo = GL30.glGenFramebuffers();
                        GL30.glBindFramebuffer(36160, tempFbo);
                        GL30.glFramebufferTexture2D(36160, 36064, 3553, glColor.getGlId(), 0);
                        GL11.glDrawBuffer(36064);
                        if (GL30.glCheckFramebufferStatus(36160) != 36053) {
                            GL30.glDeleteFramebuffers(tempFbo);
                            tempFbo = 0;
                        }
                    } else {
                        GL30.glBindFramebuffer(36160, 0);
                    }

                    Diadlo.ensureRendererInitialized();
                    Renderer2D renderer = Diadlo.getRenderer();
                    if (renderer != null) {
                        renderer.begin(width, height);

                        try {
                            this.renderDiadlo(renderer, width, height, mc);
                        } finally {
                            renderer.end();
                        }
                    }
                } catch (Exception var22) {
                    System.err.println("[Diadlo client] MainScreen render error: " + var22.getMessage());
                } finally {
                    if (tempFbo != 0) {
                        GL30.glBindFramebuffer(36160, tempFbo);
                        GL30.glFramebufferTexture2D(36160, 36064, 3553, 0, 0);
                    }

                    GlState.pop(snapshot);
                    if (tempFbo != 0) {
                        GL30.glDeleteFramebuffers(tempFbo);
                    }
                }
            }
        } else {
            context.fill(0, 0, this.width, this.height, -16777216);
        }
    }


    @Override public boolean mouseClicked(Click click, boolean doubled) {
        float mx=mouseX(click.x()), my=mouseY(click.y()), sw=canvasWidth, sh=canvasHeight;
        if(accountsPage) {
            if(click.button()==0 && inside(mx,my,(sw-760)/2,48,124,40)){accountSwitcher.keyPressed(GLFW.GLFW_KEY_ESCAPE);accountsPage=false;return true;}
            if(inside(mx,my,accountX,accountY,accountW,accountH)) return accountSwitcher.mouseClicked(mx,my,click.button());
            return true;
        }
        if(click.button()!=0)return super.mouseClicked(click,doubled);
        for(int i=0;i<3;i++)if(inside(mx,my,sw-374+5+i*102,38,100,30)){
            prefs.style=MainMenuPreferences.Style.values()[i];prefs.save();pressedIndex=-1;return true;
        }
        if(inside(mx,my,sw-218,sh-67,158,36)){
            if(diadlo.ClientBranding.TELEGRAM_URL.isBlank()) telegramNoticeUntil=System.currentTimeMillis()+3000;
            else net.minecraft.util.Util.getOperatingSystem().open(diadlo.ClientBranding.TELEGRAM_URL);
            return true;
        }
        if(prefs.style==MainMenuPreferences.Style.CLOUDS && inside(mx,my,sw/2-140,43,280,42)){
            draggingDim=true;updateDim(mx);return true;
        }
        for(int i=0;i<buttons.size();i++){
            MenuButton b=buttons.get(i);
            if(inside(mx,my,b.x,b.y,b.w,b.h)){pressedIndex=i;SoundUtil.playUi("click",1);return true;}
        }
        return super.mouseClicked(click,doubled);
    }
    @Override public boolean mouseDragged(Click click,double dx,double dy){
        if(draggingDim){updateDim(mouseX(click.x()));return true;}return super.mouseDragged(click,dx,dy);
    }
    @Override public boolean mouseReleased(Click click){
        if(draggingDim){draggingDim=false;prefs.save();return true;}
        int index=pressedIndex;pressedIndex=-1;
        if(click.button()==0 && index>=0 && index<buttons.size()){
            MenuButton b=buttons.get(index);
            if(inside(mouseX(click.x()),mouseY(click.y()),b.x,b.y,b.w,b.h)) b.action.run();
            return true;
        }
        return super.mouseReleased(click);
    }
    @Override public boolean charTyped(CharInput input){return accountsPage && accountSwitcher.charTyped(input) || super.charTyped(input);}
    @Override public boolean keyPressed(KeyInput input){
        if(accountsPage) {
            if(accountSwitcher.keyPressed(input.key()))return true;
            if(input.key()==GLFW.GLFW_KEY_ESCAPE){accountsPage=false;return true;}
        }
        return super.keyPressed(input);
    }
    @Override public boolean mouseScrolled(double x,double y,double horizontal,double vertical){
        if(accountsPage && inside(mouseX(x),mouseY(y),accountX,accountY,accountW,accountH)){accountSwitcher.scroll(vertical);return true;}
        return super.mouseScrolled(x,y,horizontal,vertical);
    }
    @Override public boolean shouldCloseOnEsc(){return false;}
    @Override public boolean shouldPause(){return false;}
    @Override public void renderBackground(DrawContext context,int mouseX,int mouseY,float deltaTicks){}
    public static class MenuButton {
        final String title;
        final String subtitle;
        final String iconGlyph;
        final FontObject iconFont;
        final boolean isHero;
        final boolean hasDot;
        final boolean hasChevron;
        final Runnable action;
        final Animation2 hoverAnim = new Animation2();
        final Animation2 pressAnim = new Animation2();
        float x;
        float y;
        float w;
        float h;

        public MenuButton(
                String title,
                String subtitle,
                String iconGlyph,
                FontObject iconFont,
                boolean isHero,
                boolean hasDot,
                boolean hasChevron,
                Runnable action) {
            this.title = title;
            this.subtitle = subtitle;
            this.iconGlyph = iconGlyph;
            this.iconFont = iconFont != null ? iconFont : FontRegistry.MON;
            this.isHero = isHero;
            this.hasDot = hasDot;
            this.hasChevron = hasChevron;
            this.action = action;
            this.hoverAnim.set(0.0);
        }

        public MenuButton(
                String title,
                String subtitle,
                String iconGlyph,
                boolean isHero,
                boolean hasDot,
                boolean hasChevron,
                Runnable action) {
            this(title, subtitle, iconGlyph, FontRegistry.MON, isHero, hasDot, hasChevron, action);
        }
    }
}
