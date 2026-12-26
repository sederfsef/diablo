package diadlo.module.impl.combat.nightix.rotation;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.scoreboard.ScoreboardEntry;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.Team;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.text.Text;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.client.MinecraftClient;

import java.util.Collection;
import java.util.Iterator;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
public final class AnarchyServerContext {
    private static final Object ANARCHY_PATTERN;

    private AnarchyServerContext() {}

    public static boolean isFuntime() {
        return isFuntimeBody();
    }

    public static int anarchy() {
        return anarchyBody();
    }

    static {
        Pattern anarchyPattern =
                Pattern.compile("(?iu)(?:анархия|anarchy)\\s*[-#№:]?\\s*(\\d{1,5})");
        ANARCHY_PATTERN = anarchyPattern;
    }

    public static int anarchyBody() {
        return $vm$2a2c9ce1b95a1397();
    }

    public static boolean isFuntimeBody() {
        MinecraftClient minecraft = MinecraftClient.getInstance();
        ClientPlayNetworkHandler connection = minecraft.getNetworkHandler();

        if (minecraft.player != null && connection != null) {
            ServerInfo serverData = connection.getServerInfo();
            String var14;
            if (serverData == null) {
                var14 = "";
            } else {
                String ip = serverData.address;
                Locale root = Locale.ROOT;
                var14 = ip.toLowerCase(root);
            }

            String var17 = connection.getBrand();
            String var18;
            if (var17 == null) {
                var18 = "";
            } else {
                String var19 = connection.getBrand();
                Locale root2 = Locale.ROOT;
                var18 = var19.toLowerCase(root2);
            }

            return !((!var14.contains("funtime")) && (!var18.contains("funtime")));
        } else {
            return false;
        }
    }

    public static int $vm$2a2c9ce1b95a1397() {
        ClientWorld level = MinecraftClient.getInstance().world;
        if (level == null) {
            return -1;
        } else {
            Scoreboard scoreboard = level.getScoreboard();
            ScoreboardDisplaySlot sidebar = ScoreboardDisplaySlot.SIDEBAR;
            ScoreboardObjective displayObjective = scoreboard.getObjectiveForSlot(sidebar);
            if (displayObjective == null) {
                return -1;
            } else {
                int var18 = $vm$c136da6916203cdb(displayObjective.getDisplayName().getString());
                if (var18 >= 0) {
                    return var18;
                } else {
                    Iterator var20 =
                            ((Collection) scoreboard.getScoreboardEntries(displayObjective)).iterator();

                    int var29;
                    do {
                        if (!var20.hasNext()) {
                            return -1;
                        }

                        Object var22 = var20.next();
                        ScoreboardEntry var23 = (ScoreboardEntry) var22;
                        String var24 = var23.owner();
                        Team playersTeam = scoreboard.getScoreHolderTeam(var24);
                        Text var26 = var23.name();

                        var29 =
                                $vm$c136da6916203cdb(
                                        Team.decorateName(playersTeam, var26)
                                                .getString());
                    } while (var29 < 0);

                    return var29;
                }
            }
        }
    }

    public static int $vm$c136da6916203cdb(Object var0) {
        try {
            if (var0 != null) {
                if (!((String) var0).isBlank()) {
                    Object anarchyPattern = ANARCHY_PATTERN;
                    Object var14 = ((String) var0).replace('\u2013', '-').replace('\u2014', '-');
                    Matcher var15 = ((Pattern) anarchyPattern).matcher((CharSequence) var14);
                    boolean var16 = var15.find();
                    int var19;
                    if (var16) {
                        var19 = Integer.parseInt(var15.group((byte) 1));
                    } else {
                        var19 = -1;
                    }

                    return var19;
                }
            }

            return -1;
        } catch (Throwable recoveredFailure) {
            throw diadlo.module.impl.combat.nightix.recovery.ReferenceConversions.rethrow(recoveredFailure);
        }
    }
}
