package com.ebicep.warlords.simulacra;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.PlayerInfoData;
import com.comphenix.protocol.wrappers.WrappedChatComponent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SimulacraTabListener {
    private static final Map<UUID, WrappedChatComponent> DISPLAY_NAMES =
            new ConcurrentHashMap<>();

    public static void register(JavaPlugin plugin) {
        ProtocolLibrary.getProtocolManager().addPacketListener(
                new PacketAdapter(
                        plugin,
                        ListenerPriority.NORMAL,
                        PacketType.Play.Server.PLAYER_INFO
                ) {
                    @Override
                    public void onPacketSending(PacketEvent event) {
                        List<PlayerInfoData> original = event.getPacket().getPlayerInfoDataLists().read(0);
                        boolean hasSimulacrum = original.stream().anyMatch(data -> DISPLAY_NAMES.containsKey(data.getProfileId()));
                        if(!hasSimulacrum){return;}

                        if (original == null || original.isEmpty()) {
                            return;
                        }

                        List<PlayerInfoData> modified = new ArrayList<>(original.size());
                        boolean changed = false;

                        for (PlayerInfoData data : original) {
                            WrappedChatComponent displayName = DISPLAY_NAMES.get(data.getProfileId());

                            if (displayName == null) {
                                modified.add(data);
                                continue;
                            }

                            modified.add(new PlayerInfoData(
                                    data.getProfileId(),
                                    data.getLatency(),
                                    data.isListed(),
                                    data.getGameMode(),
                                    data.getProfile(),
                                    displayName,
                                    data.isShowHat(),
                                    data.getListOrder(),
                                    data.getRemoteChatSessionData()
                            ));

                            changed = true;
                        }

                        if (changed) {
                            event.getPacket().getPlayerInfoDataLists()
                                    .write(0, modified);
                        }
                    }
                }
        );
    }

    public static void setDisplayName(UUID uuid, Component component) {
        String json = GsonComponentSerializer.gson().serialize(component);
        DISPLAY_NAMES.put(uuid, WrappedChatComponent.fromJson(json));
    }

    public static void forget(UUID uuid) {
        DISPLAY_NAMES.remove(uuid);
    }

}
