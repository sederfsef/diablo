package diadlo.module.api;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import diadlo.Diadlo;
import diadlo.engine.core.Delta;
import diadlo.module.impl.combat.AntiBot;
import diadlo.module.impl.combat.ArmorAlert;
import diadlo.module.impl.combat.AttackAura;
import diadlo.module.impl.combat.BackTrack;
import diadlo.module.impl.combat.AutoMessage;
import diadlo.module.impl.combat.AutoSwap;
import diadlo.module.impl.combat.AutoTotem;
import diadlo.module.impl.combat.DonutSMP;
import diadlo.module.impl.combat.GodMode;
import diadlo.module.impl.combat.HitBox;
import diadlo.module.impl.combat.MaceHelper;
import diadlo.module.impl.combat.NoFriendDamage;
import diadlo.module.impl.combat.Velocity;
import diadlo.module.impl.misc.Assist;
import diadlo.module.impl.misc.AuctionHelper;
import diadlo.module.impl.misc.AutoAccept;
import diadlo.module.impl.misc.AutoFix;
import diadlo.module.impl.misc.ClickGui;
import diadlo.module.impl.misc.ElytraSwap;
import diadlo.module.impl.misc.ItemDumper;
import diadlo.module.impl.misc.ItemHelper;
import diadlo.module.impl.misc.NameProtect;
import diadlo.module.impl.misc.PotionTracker;
import diadlo.module.impl.misc.ScoreboardHealth;
import diadlo.module.impl.misc.SendDropper;
import diadlo.module.impl.misc.UseTracker;
import diadlo.module.impl.movement.AirStuck;
import diadlo.module.impl.movement.AutoSprint;
import diadlo.module.impl.movement.FreeCamera;
import diadlo.module.impl.movement.InventoryWalk;
import diadlo.module.impl.movement.NoDelay;
import diadlo.module.impl.movement.NoPush;
import diadlo.module.impl.movement.NoSlow;
import diadlo.module.impl.player.AutoBuy;
import diadlo.module.impl.player.AutoEat;
import diadlo.module.impl.player.MineHelper;
import diadlo.module.impl.player.AutoPotion;
import diadlo.module.impl.player.AutoSell;
import diadlo.module.impl.player.AutoTool;
import diadlo.module.impl.player.ChestStealer;
import diadlo.module.impl.player.ClickAction;
import diadlo.module.impl.player.ClickPearl;
import diadlo.module.impl.player.FastBreak;
import diadlo.module.impl.player.ItemRelease;
import diadlo.module.impl.player.ItemScroller;
import diadlo.module.impl.player.ItemsCooldown;
import diadlo.module.impl.player.LockSlot;
import diadlo.module.impl.player.MineViewer;
import diadlo.module.impl.player.NoEntityTrace;
import diadlo.module.impl.player.NoInteract;
import diadlo.module.impl.player.OpenWalls;
import diadlo.module.impl.visuals.Ambience;
import diadlo.module.impl.visuals.AmbienceEffects;
import diadlo.module.impl.visuals.Animations;
import diadlo.module.impl.visuals.ArmorDurabilityView;
import diadlo.module.impl.visuals.ArmorIndication;
import diadlo.module.impl.visuals.Arrows;
import diadlo.module.impl.visuals.AspectRatio;
import diadlo.module.impl.visuals.BetterTab;
import diadlo.module.impl.visuals.BlockEsp;
import diadlo.module.impl.visuals.BlockOverlay;
import diadlo.module.impl.visuals.Butterflies;
import diadlo.module.impl.visuals.Cosmetics;
import diadlo.module.impl.visuals.CustomHand;
import diadlo.module.impl.visuals.CustomSky;
import diadlo.module.impl.visuals.FakePlayer;
import diadlo.module.impl.visuals.FireFly;
import diadlo.module.impl.visuals.FullBright;
import diadlo.module.impl.visuals.Interface;
import diadlo.module.impl.visuals.ItemPhysic;
import diadlo.module.impl.visuals.ItemReplacer;
import diadlo.module.impl.visuals.JumpCircle;
import diadlo.module.impl.visuals.KillEffect;
import diadlo.module.impl.visuals.MaceSounds;
import diadlo.module.impl.visuals.Nametags;
import diadlo.module.impl.visuals.NoRender;
import diadlo.module.impl.visuals.Particles;
import diadlo.module.impl.visuals.PopChams;
import diadlo.module.impl.visuals.Predictions;
import diadlo.module.impl.visuals.Previews;
import diadlo.module.impl.visuals.SeeInvisibles;
import diadlo.module.impl.visuals.ShaderESP;
import diadlo.module.impl.visuals.ShaderHands;
import diadlo.module.impl.visuals.Structures;
import diadlo.module.impl.visuals.ThemeModule;
import diadlo.module.impl.visuals.TargetESPOptions;
import diadlo.module.impl.visuals.ThirdPerson;
import diadlo.module.impl.visuals.Tracers;
import diadlo.module.impl.visuals.Trails;
import diadlo.module.impl.visuals.ViewModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@Environment(EnvType.CLIENT)
public class ModuleManager {
    public ArrayList<Module> module = new ArrayList<>();
    private final Map<Class<?>, Module> classCache = new HashMap<>();

    public void init() {
        this.module.add(new diadlo.module.impl.misc.SessionHandoff());
        this.module.add(new diadlo.module.impl.misc.SessionMode());
        this.module.add(new diadlo.module.impl.combat.CreeperGuard());
        this.module.add(new diadlo.module.impl.player.AutoSugarCane());
        this.module.add(new AutoSprint());
        this.module.add(new AirStuck());
        this.module.add(new InventoryWalk());
        this.module.add(new NoDelay());
        this.module.add(new ThemeModule());
        this.module.add(new JumpCircle());
        this.module.add(new AuctionHelper());
        this.module.add(new AttackAura());
        this.module.add(new BackTrack());
        this.module.add(new Velocity());
        this.module.add(new MaceHelper());
        this.module.add(new AutoSwap());
        this.module.add(new AutoTotem());
        this.module.add(new AntiBot());
        this.module.add(new Assist());
        this.module.add(new NoFriendDamage());
        this.module.add(new NameProtect());
        this.module.add(new ClickGui());
        this.module.add(new diadlo.module.impl.misc.Optimization());
        this.module.add(new NoRender());
        this.module.add(new Ambience());
        this.module.add(new AmbienceEffects());
        this.module.add(new CustomSky());
        this.module.add(new FullBright());
        this.module.add(new AutoEat());
        this.module.add(new Nametags());
        this.module.add(new Trails());
        this.module.add(new SeeInvisibles());
        this.module.add(new Tracers());
        this.module.add(new BlockEsp());
        this.module.add(new Predictions());
        this.module.add(new ItemPhysic());
        this.module.add(new CustomHand());
        this.module.add(new HitBox());
        this.module.add(new NoEntityTrace());
        this.module.add(new ChestStealer());
        this.module.add(new AutoAccept());
        this.module.add(new AutoFix());
        this.module.add(new ItemDumper());
        this.module.add(new OpenWalls());
        this.module.add(new FastBreak());
        this.module.add(new MineHelper());
        this.module.add(new AutoTool());
        this.module.add(new MineViewer());
        this.module.add(new LockSlot());
        this.module.add(new NoInteract());
        this.module.add(new NoPush());
        this.module.add(new FreeCamera());
        this.module.add(new GodMode());
        this.module.add(new AutoPotion());
        this.module.add(new ShaderHands());
        this.module.add(new KillEffect());
        this.module.add(new TargetESPOptions());
        this.module.add(new ShaderESP());
        this.module.add(new FireFly());
        this.module.add(new Particles());
        this.module.add(new Cosmetics());
        this.module.add(new AutoBuy());
        this.module.add(new AutoSell());
        this.module.add(new ItemReplacer());
        this.module.add(new diadlo.module.impl.visuals.Hud());
        this.module.add(new Interface());
        this.module.add(new AspectRatio());
        this.module.add(new diadlo.module.impl.visuals.MotionBlur());
        this.module.add(new diadlo.module.impl.visuals.Fog());
        this.module.add(new Structures());
        this.module.add(new Butterflies());
        this.module.add(new MaceSounds());
        this.module.add(new UseTracker());
        this.module.add(new PotionTracker());
        this.module.add(new ClickAction());
        this.module.add(new ItemHelper());
        this.module.add(new ItemScroller());
        this.module.add(new ElytraSwap());
        this.module.add(new SendDropper());
        this.module.add(new AutoMessage());
        this.module.add(new NoSlow());
        this.module.add(new ItemsCooldown());
        this.module.add(new ThirdPerson());
        this.module.add(new Arrows());
        this.module.add(new Previews());
        this.module.add(new ViewModel());
        this.module.add(new Animations());
        this.module.add(new PopChams());
        this.module.add(new ClickPearl());
        this.module.add(new BlockOverlay());
        this.module.add(new ArmorAlert());
        this.module.add(Delta.h().d().t().X());
        this.module.add(Delta.h().d().t().Y());
        this.module.add(Delta.h().d().t().T());
        this.module.add(Delta.h().d().t().aH());

        for (Module m : this.module) {
            this.classCache.put(m.getClass(), m);
            if (m.defaultEnabled || m.enable) {
                try {
                    m.onEnable();
                } catch (Exception var4) {
                    System.err.println(
                            "[Diadlo client] Error enabling default module "
                                    + m.name
                                    + ": "
                                    + var4.getMessage());
                }
            }
        }
    }

    public ArrayList<Module> getModules() {
        return this.module;
    }

    public <T extends Module> T get(Class<T> clazz) {
        Module cached = this.classCache.get(clazz);
        return cached != null
                ? clazz.cast(cached)
                : this.module.stream()
                        .filter(module -> clazz.isAssignableFrom(module.getClass()))
                        .map(clazz::cast)
                        .findFirst()
                        .orElse(null);
    }

    public Module getModule(Class<?> class1) {
        for (Module module1 : this.module) {
            if (module1.getClass() == class1) {
                return module1;
            }
        }

        return null;
    }

    public ArrayList<Module> getType(Category category) {
        ArrayList<Module> modules = new ArrayList<>();

        for (Module module1 : this.module) {
            if (module1.category == category && !module1.hiddenFromGui) {
                modules.add(module1);
            }
        }

        return modules;
    }

    public Module[] getBind(int bind) {
        return bind == -1
                ? new Module[0]
                : Diadlo.get.manager.module.stream()
                        .filter(module -> module.bind == bind)
                        .toArray(Module[]::new);
    }

    public Module get(String name) {
        for (Module m : this.module) {
            if (m.name.equalsIgnoreCase(name)) {
                return m;
            }
        }

        return null;
    }
}
