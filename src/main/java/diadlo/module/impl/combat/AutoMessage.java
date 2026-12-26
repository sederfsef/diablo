package diadlo.module.impl.combat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;

import diadlo.event.EventInit;
import diadlo.event.impl.EventPacket;
import diadlo.event.lifecycle.ClientTickEvent;
import diadlo.event.player.AttackEvent;
import diadlo.module.api.Category;
import diadlo.module.api.IModule;
import diadlo.module.api.Module;
import diadlo.module.api.setting.impl.StringSetting;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@IModule(
        name = "AutoMessage",
        description = "Отправляет сообщение игроку после его убийства",
        category = Category.MISC,
        bind = -1)
@Environment(EnvType.CLIENT)
public class AutoMessage extends Module {
    private final StringSetting message = new StringSetting("Сообщение", "Хорошая игра!");
    private final Map<Integer, Float> lastHealthMap = new HashMap<>();
    private final Set<Integer> combatPlayers = new HashSet<>();

    public AutoMessage() {
        this.addSettings(this.message);
    }

    @EventInit
    public void onAttack(AttackEvent event) {
        if (event.getTarget() instanceof PlayerEntity targetPlayer) {
            this.combatPlayers.add(targetPlayer.getId());
            this.lastHealthMap.put(targetPlayer.getId(), targetPlayer.getHealth());
        }
    }

    @EventInit
    public void onPacket(EventPacket e) {
        if (!e.isSend()
                && e.getPacket() instanceof EntityStatusS2CPacket packet
                && packet.getStatus() == 3) {
            mc.execute(() -> {
                if (mc.world == null || mc.player == null) return;
                if (packet.getEntity(mc.world) instanceof PlayerEntity player && player != mc.player) {
                    int entityId = player.getId();
                    if (this.combatPlayers.remove(entityId)) {
                        this.lastHealthMap.remove(entityId);
                        this.sendMessageToPlayer(player.getName().getString());
                    }
                }
            });
        }
    }

    @EventInit
    public void onTick(ClientTickEvent event) {
        if (mc.world != null && mc.player != null) {
            if (mc.player.getAttacking() instanceof PlayerEntity player) {
                this.combatPlayers.add(player.getId());
            }

            for (PlayerEntity player : mc.world.getPlayers()) {
                if (player != mc.player && !player.isRemoved()) {
                    int entityId = player.getId();
                    if (this.combatPlayers.contains(entityId)) {
                        float currentHealth = player.getHealth();
                        Float lastHealth = this.lastHealthMap.get(entityId);
                        if (lastHealth != null) {
                            if (lastHealth > 0.0F && currentHealth <= 0.0F) {
                                this.sendMessageToPlayer(player.getName().getString());
                                this.lastHealthMap.remove(entityId);
                                this.combatPlayers.remove(entityId);
                            } else {
                                this.lastHealthMap.put(entityId, currentHealth);
                            }
                        } else {
                            this.lastHealthMap.put(entityId, currentHealth);
                        }
                    }
                }
            }

            this.lastHealthMap
                    .entrySet()
                    .removeIf(entry -> mc.world.getEntityById(entry.getKey()) == null);
            this.combatPlayers.removeIf(id -> mc.world.getEntityById(id) == null);
        }
    }

    private void sendMessageToPlayer(String playerName) {
        if (mc.getNetworkHandler() != null) {
            String text = (this.message.get().substring(0, Math.min(this.message.get().length(), 180)) + " | Diadlo client");
            if (text != null && !text.isBlank())
                mc.getNetworkHandler().sendChatCommand("msg " + playerName + " " + text);
        }
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.lastHealthMap.clear();
        this.combatPlayers.clear();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.lastHealthMap.clear();
        this.combatPlayers.clear();
    }
}
