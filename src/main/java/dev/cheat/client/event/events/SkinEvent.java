package dev.cheat.client.event.events;

import com.mojang.authlib.GameProfile;
import dev.cheat.client.event.Event;
import net.minecraft.world.entity.player.PlayerSkin;

/**
 * Lets modules show another skin, cape, elytra or model for a player (SkinChanger, cape cosmetics).
 *
 * <p><b>When:</b> on the client thread, every call of {@code PlayerInfo.getSkin()}: when the player renderer
 * extracts a player each frame, for the tab list heads and the inventory preview. Hot (per player per frame). Only
 * built while a handler is subscribed. Not for players without a tab list entry (NPCs keep their own skin), and
 * not for player heads and mannequins.</p>
 *
 * <p>{@link #getSkin()} starts as the loaded skin, the default skin while loading. Build a replacement with
 * {@code new PlayerSkin(body, cape, elytra, model, secure)} from {@code ClientAsset.Texture} resources (for example
 * the textures of another player's skin). Only this client sees the change.</p>
 */
public final class SkinEvent extends Event {
    private final GameProfile profile;
    private PlayerSkin skin;

    public SkinEvent(GameProfile profile, PlayerSkin skin) {
        this.profile = profile;
        this.skin = skin;
    }

    public GameProfile getProfile() {
        return profile;
    }

    public PlayerSkin getSkin() {
        return skin;
    }

    public void setSkin(PlayerSkin skin) {
        this.skin = skin;
    }
}
