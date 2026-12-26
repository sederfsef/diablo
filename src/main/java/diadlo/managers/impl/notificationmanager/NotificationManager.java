package diadlo.managers.impl.notificationmanager;

import net.minecraft.client.MinecraftClient;

import diadlo.utils.render.font.Fonts;
import diadlo.utils.render.font.StyledFont;

import java.util.LinkedList;
import java.util.List;

public class NotificationManager {
    private static final List<AbstractNotification> notifications = new LinkedList<>();
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    public static synchronized void addNotification(AbstractNotification notification) {
        if (mc.getWindow() != null) {
            notification.getYAnimation().setValue(mc.getWindow().getScaledHeight() / 2.0F + 21.0F);
        }

        notification.getYAnimation().update(13.5F);
        notifications.add(0, notification);
        if (notifications.size() > 10) {
            for (int i = 10; i < notifications.size(); i++) {
                notifications.get(i).expireNow();
            }
        }
    }

    public static synchronized boolean hasActiveNotifications() {
        return !notifications.isEmpty();
    }

    public static void addNotification(String icon, String message, int color) {
        addNotification(new FontNotification(icon, message, color));
    }

    public static void addNotification(String icon, String message) {
        addNotification(new FontNotification(icon, message, -1));
    }

    public static void addNotification(
            StyledFont[] iconFont, String icon, String message, int color) {
        addNotification(new FontNotification(iconFont, icon, message, color));
    }

    public static void addNotification(StyledFont[] iconFont, String icon, String message) {
        addNotification(new FontNotification(iconFont, icon, message, -1));
    }

    public static synchronized void render(Object matrixStack) {
        if (mc.getWindow() != null) {
            float startY = mc.getWindow().getScaledHeight() / 2.0F + 21.0F;
            notifications.removeIf(n -> n.isExpired() && n.getAlphaAnimation().isDone());

            for (AbstractNotification notification : notifications) {
                float width;
                if (notification instanceof FontNotification fontNotification) {
                    String title = fontNotification.getTitle();
                    StyledFont[] iconFont = fontNotification.getIconFont();
                    int iconSize = iconFont == Fonts.stal_icons ? 18 : 17;
                    if (title != null && !title.isEmpty()) {
                        width =
                                iconFont[iconSize].getWidth(title)
                                        + Fonts.sf_semibold[12].getWidth(notification.getMessage())
                                        + 8.0F;
                    } else {
                        width = Fonts.sf_semibold[12].getWidth(notification.getMessage()) + 4.0F;
                    }
                } else {
                    width = Fonts.sf_semibold[12].getWidth(notification.getMessage()) + 4.0F;
                }

                float totalW = width + 16.5F;
                float x = (mc.getWindow().getScaledWidth() - totalW) / 2.0F;
                notification.render(x, startY, matrixStack);
                startY += 15.0F;
            }
        }
    }
}
