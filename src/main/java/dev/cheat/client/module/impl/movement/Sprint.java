package dev.cheat.client.module.impl.movement;

import dev.cheat.client.event.Subscribe;
import dev.cheat.client.event.events.PlayerTickEvent;
import dev.cheat.client.event.events.SprintEvent;
import dev.cheat.client.module.Category;
import dev.cheat.client.module.Module;
import dev.cheat.client.module.setting.BooleanSetting;
import net.minecraft.world.phys.Vec2;

/**
 * Example: holds a key with {@link PlayerTickEvent} and changes a vanilla decision with {@link SprintEvent}.
 */
public final class Sprint extends Module {
    private final BooleanSetting omniSprint = bool("Omni Sprint", false);
    private final BooleanSetting sideSprint = bool("Side Sprint", false).visibleIf(omniSprint::get);

    public Sprint() {
        super("Sprint", "Keeps the sprint key held down.", Category.MOVEMENT);
    }

    @Subscribe
    private void onPlayerTick(PlayerTickEvent event) {
        mc.options.keySprint.setDown(true);
    }

    /**
     * Omni Sprint: also sprint backwards (and sideways with Side Sprint). Food, item use, sneaking and the other
     * vanilla conditions still apply.
     */
    @Subscribe
    private void onSprint(SprintEvent event) {
        if (!omniSprint.get()) return;
        Vec2 move = event.getPlayer().input.getMoveVector();
        boolean allowed = event.isMoving() && (sideSprint.get() || move.x == 0);
        event.setResult(event.resultWithDirection(event.isMovingForward() || allowed));
    }

    @Override
    protected void onDisable() {
        mc.options.keySprint.setDown(false);
    }
}
