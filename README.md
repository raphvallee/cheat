<img src="assets/icon.svg" width="64" height="64" alt="">

# Cheat

A client template for Minecraft **26.3** in the style of LiquidBounce, built as a client-side
[Fabric](https://fabricmc.net) mod.

## How it works

1. [Fabric Loom](https://docs.fabricmc.net/develop/loom/) downloads Minecraft 26.3 and sets up the dev environment.
   Since 26.1 the game ships unobfuscated, so no mappings are needed (plugin id `net.fabricmc.fabric-loom`).
2. Mixins in [`dev.cheat.client.mixin`](src/main/java/dev/cheat/client/mixin) hook into vanilla methods and post
   events on the client's own `EventBus`. They are listed in
   [`cheat.mixins.json`](src/main/resources/cheat.mixins.json).
3. Fabric Loader calls [`ClientEntrypoint`](src/main/java/dev/cheat/client/ClientEntrypoint.java) (a
   `ClientModInitializer`) during game startup, which starts the client. The config is saved from mixins on
   `Minecraft.close` and `Minecraft.emergencySaveAndCrash`.

The mixin config sets `"defaultRequire": 1`: if an injection target stops matching, for example after a Minecraft
update, the game fails as soon as the class loads, and the error names the missing target.

The client needs only Fabric Loader, not Fabric API.

## Requirements

- JDK 25 to run Gradle. The Minecraft Launcher ships one at
  `C:\Program Files (x86)\Minecraft Launcher\runtime\java-runtime-epsilon\windows-x64\java-runtime-epsilon`.
- If no JDK 25 is installed, the foojay plugin provisions one for compilation.

```sh
export JAVA_HOME="/c/Program Files (x86)/Minecraft Launcher/runtime/java-runtime-epsilon/windows-x64/java-runtime-epsilon"
```

## Tasks

| Command                                             | What it does                                                                                                                                                                                                                                                                        |
|-----------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `./gradlew build`                                   | Builds the mod jar, `build/libs/Cheat-<version>.jar`                                                                                                                                                                                                                                |
| `./gradlew runClient`                               | Starts an offline dev session with `run/` as the game directory                                                                                                                                                                                                                     |
| `./gradlew runClient -PquickWorld="New World"`      | Same, but joins a world from `run/saves` directly                                                                                                                                                                                                                                   |
| `./gradlew runClientOnline`                         | Starts a dev session logged in with your Microsoft account, so you can join online-mode servers. The first run prints a code to enter at microsoft.com/link. The login is cached in `~/.gradle/caches/client-template/auth/microsoft.json`, delete it to log out or switch accounts |
| `./gradlew runClientOnline -PquickServer=host:port` | Same, but joins that server directly                                                                                                                                                                                                                                                |
| `./gradlew installMod`                              | Copies the mod jar into `.minecraft/mods`. Install Fabric Loader for 26.3 first with the [Fabric installer](https://fabricmc.net/use/installer/), then start its profile from the official launcher                                                                               |
| `./gradlew genSources`                              | Decompiles Minecraft with Loom (Vineflower) and attaches the sources in the IDE                                                                                                                                                                                                     |

The client name and version, and the Minecraft, Loader and Loom versions, are set in `gradle.properties`. The mod id
is the client name in lower case.

## In game

- **Right Shift** opens the ClickGUI.
    - Left-click a module to toggle it. Right-click it to show its settings and key bind.
    - Drag a panel by its header. Right-click a header to collapse the panel.
    - Scroll to move through long panels. Right-click a slider to reset it.
    - Set the GUI size with ClickGUI > Scale: click the value, type a number (0.5-2) and press Enter. The scale is
      capped so the GUI always fits in the window.
- Chat commands use the `.` prefix:
    - `.help`
    - `.t <module>` toggles a module.
    - `.bind <module> <key|none>` sets or clears a key bind (keyboard keys only).
    - `.set <module> [setting] [value]` lists or changes settings.
    - `.hide <module>` hides a module from the HUD list.
    - `.config <save|load|list> [name]` manages named configs. Names are case-insensitive and use letters, digits, `_`,
      `-` and `.`. Loading a config replaces everything: values it does not contain go back to their defaults.
    - A chat message is a command only when the `.` is followed by a letter, so `...` or `.5` are sent as normal chat.
- The config is stored in `<gameDir>/cheat/config.json`. It is saved when the GUI closes, when the game exits and when
  it crashes. A config that cannot be read is renamed to `config.broken-<date>.json` and the defaults are used, so it is
  never overwritten.

## Layout

```
buildSrc/                     MicrosoftAuth (login for runClientOnline)
src/main/resources/
  fabric.mod.json             mod metadata, entrypoint, mixin config
  cheat.mixins.json           list of mixins
src/main/java/dev/cheat/client/
  ClientEntrypoint.java       Fabric client entrypoint
  Client.java                 startup / shutdown, managers
  mixin/                      every vanilla modification, posts events
  event/                      EventBus, @Subscribe, events/
  module/                     Module, Category, ModuleManager, setting/, impl/
  command/                    Command, CommandManager, impl/
  config/ConfigManager.java   JSON save/load
  gui/clickgui/               ClickGuiScreen, Panel, Theme, component/
  util/                       ChatUtil, PacketUtil, RenderUtil, KeyUtil, ColorUtil, TimerUtil
```

## Events

| Event                               | Fired from                                                            | Notes                                                            |
|-------------------------------------|-----------------------------------------------------------------------|------------------------------------------------------------------|
| `TickEvent` (PRE/POST)              | `Minecraft.tick`                                                      | every client tick                                                |
| `PlayerTickEvent`                   | `LocalPlayer.tick`                                                    | in world only, main module logic                                 |
| `SprintEvent` (START/STOP)          | `LocalPlayer.canStartSprinting` / `shouldStopRunSprinting`            | decide sprint start/stop, can replace the forward-only rule      |
| `MoveInputEvent`                    | end of `LocalPlayer.applyInput`                                       | writable `xxa`/`zza` and jump, after the vanilla slowdowns       |
| `MoveYawEvent` (JUMP/MOVE)          | `LivingEntity.jumpFromGround` / `Entity.moveRelative`                 | movement yaw without changing the real rotation                  |
| `MotionEvent` (PRE/POST)            | `LocalPlayer.sendChanges`                                             | yaw, pitch and onGround can be spoofed in PRE, also while riding |
| `PacketSendEvent`                   | `Connection.send`                                                     | cancellable, client connection only                              |
| `PacketReceiveEvent`                | `Connection.channelRead0` / `ClientPacketListener.handleBundlePacket` | cancellable, **Netty thread** (bundled packets: client thread)   |
| `KeyInputEvent` / `MouseInputEvent` | `KeyboardHandler.keyPress` / `MouseHandler.onButton`                  | cancellable                                                      |
| `Render2DEvent`                     | `Hud.extractRenderState`                                              | draw with `GuiGraphicsExtractor`, ARGB colors                    |
| `Render3DEvent`                     | `Minecraft.renderFrame`                                               | draw with `Gizmos` / `RenderUtil.box` in world coordinates       |
| `ChatSendEvent`                     | `ChatScreen.handleChatInput`                                          | cancellable                                                      |
| `WorldChangeEvent`                  | `Minecraft.setLevel` / `disconnect` / `clearClientLevel`              | level is `null` when leaving                                     |

### Hooks for more modules

Each event class documents when it fires and what it can change. Events marked *hot* fire very often and are only
built while a handler is subscribed.

| Event                                            | Fired from                                                                     | For                      |
|--------------------------------------------------|--------------------------------------------------------------------------------|--------------------------|
| `MouseTurnEvent`                                 | `LocalPlayer.turn` call in `MouseHandler.turnPlayer`, cancellable              | FreeLook                 |
| `CameraSetupEvent`                               | `Camera.alignWithEntity`, before the third-person offset                       | FreeLook, preview        |
| `CameraClipEvent`                                | `Camera.getMaxZoom` call, third-person distance and block collision            | CameraClip               |
| `FovEvent` (WORLD/HAND)                          | return of `Camera.calculateFov` / `calculateHudFov`, no slider clamp           | Zoom, CustomFOV          |
| `HurtCamEvent`                                   | `GameRenderer.bobHurt`, cancellable                                            | NoHurtCam                |
| `BlockVisibilityEvent` / `BlockFaceCullEvent`    | `SectionCompiler.compile` / `ModelBlockRenderer.shouldRenderFace`, *hot*, worker threads; call `RenderUtil.reloadChunks()` after a change | XRay |
| `LightmapEvent`                                  | end of `LightmapRenderStateExtractor.extract`, writable lightmap inputs        | Fullbright               |
| `EntityRenderStateEvent`                         | end of `EntityRenderDispatcher.extractEntity`, *hot*                           | Chams, rotation preview  |
| `EntitySubmitEvent`                              | `EntityRenderDispatcher.submit`, cancellable, *hot*                            | Chams                    |
| `EntityCullEvent`                                | return of `LevelExtractor.isEntityVisible`, *hot*                              | Chams through walls      |
| `RenderOverlayEvent`                             | fire, water, in-block, totem, vignette, spyglass, helmet, powder snow, portal, nausea and weather overlays, cancellable | NoRender |
| `ParticleEvent`                                  | `ParticleEngine.add`, cancellable, *hot*                                       | NoRender                 |
| `HeldItemRenderEvent` (ARM/ITEM)                 | `FirstPersonHandsAndItemsRenderer`, pose, swing and equip progress, cancellable | Animations, ViewModel   |
| `TextReplaceEvent`                               | `Font.prepareText` / `Font.width`, *hot*                                       | NameProtect              |
| `HudElementEvent`                                | crosshair, effects, boss bar, scoreboard, action bar and title in `Hud`, cancellable | HUD clean-up       |
| `EdgeBackOffEvent`                               | `isStayingOnGroundSurface` in `Player.maybeBackOffFromEdge`                    | SafeWalk, Eagle          |
| `PushEvent` (ENTITY/FLUID/BLOCK)                 | `Entity.push`, fluid current, `LocalPlayer.moveTowardsClosestSpace`, cancellable | NoPush                 |
| `FluidCollisionEvent`                            | return of `LiquidBlock.getCollisionShape` for the local player                 | Jesus                    |
| `AttackSlowdownEvent`                            | motion factor and sprint stop in `Player.causeExtraKnockback`                  | KeepSprint               |
| `HitboxEvent`                                    | `getPickRadius` in `ProjectileUtil.getEntityHitResult`, *hot*                  | Hitboxes                 |
| `PortalScreenEvent`                              | `Screen.isAllowedInPortal` in `LocalPlayer.handlePortalTransitionEffect`        | PortalMenu               |

### Hooks for LiquidBounce-style modules

These events cover the vanilla code paths that LiquidBounce's modules depend on. As above, *hot* events are only built
while a handler is subscribed, and events on shared code (entities, blocks, effects) only fire for the local player.

#### Input, combat and interaction

| Event                                     | Fired from                                                                         | For                                            |
|-------------------------------------------|------------------------------------------------------------------------------------|------------------------------------------------|
| `MoveKeysEvent`                           | after `input.tick()` in `LocalPlayer.aiStep`, writable key presses and move vector | Eagle, Sneak, AutoWalk, InventoryMove, SnapTap |
| `KeyBindingEvent`                         | return of `KeyMapping.isDown`, *hot*                                               | AutoBow, SmartEat, AutoBreak                   |
| `MouseScrollEvent`                        | `MouseHandler.onScroll`, cancellable (also the hotbar scroll)                      | Zoom, CameraClip                               |
| `AttackEvent` (PRE/POST)                  | `MultiPlayerGameMode.attack`, PRE cancellable                                      | Criticals, AutoWeapon, SuperKnockback          |
| `ClickEvent` (ATTACK/CONTINUE_ATTACK/USE) | `Minecraft.startAttack` / `continueAttack` / `startUseItem`, cancellable           | AutoClicker, FastPlace                         |
| `MultiActionEvent`                        | use-while-breaking and attack / break-while-using checks in `Minecraft`            | MultiActions                                   |
| `InteractEvent` (ENTITY/BLOCK/ITEM)       | `MultiPlayerGameMode.interact` / `useItemOn` / `useItem`, cancellable              | Scaffold, NoInteract                           |
| `BlockBreakEvent` (START/ABORT)           | `MultiPlayerGameMode.startDestroyBlock` / `stopDestroyBlock`, cancellable          | AutoTool, AbortBreaking, Nuker                 |
| `BlockBreakProgressEvent`                 | `getDestroyProgress` in `continueDestroyBlock`, writable delta                     | FastBreak, PacketMine                          |
| `BreakSpeedEvent`                         | return of `Player.getDestroySpeed`, switchable water and air penalties             | NoSlowBreak, AutoTool                          |
| `ReachEvent` (ENTITY/BLOCK)               | return of `Player.entityInteractionRange` / `blockInteractionRange`                | Reach                                          |
| `BlockPickEvent`                          | block raycast in `LocalPlayer.pick`, fluids or a replaced result                   | LiquidPlace, GhostHand                         |

#### Movement

| Event                                                          | Fired from                                                                           | For                              |
|----------------------------------------------------------------|--------------------------------------------------------------------------------------|----------------------------------|
| `PlayerMoveEvent`                                              | start of `Entity.move` for the local player, writable movement                       | Speed, Strafe, Fly, Anchor       |
| `JumpEvent` (PRE/POST)                                         | `LivingEntity.jumpFromGround`, PRE cancellable with writable power                   | HighJump, LongJump               |
| `JumpGroundEvent`                                              | ground part of the jump check in `LivingEntity.aiStep`                               | AirJump                          |
| `BlockCollisionEvent`                                          | `BlockStateBase.getCollisionShape` with the local player's context, *hot*            | Phase, BlockWalk, AvoidHazards   |
| `BlockPhysicsEvent` (FRICTION/SPEED_FACTOR/JUMP_FACTOR/BOUNCE) | block friction in `travelInAir`, `getBlockSpeedFactor`, `getBlockJumpFactor`, bounce | NoSlow, TerrainSpeed, AntiBounce |
| `StuckInBlockEvent`                                            | `Entity.makeStuckInBlock`, cancellable, writable multiplier                          | NoWeb, NoSlow                    |
| `FluidTravelEvent`                                             | `shouldTravelInFluid` in `LivingEntity.travel`                                       | NoSlow in fluids                 |
| `StepHeightEvent` / `StepEvent`                                | return of `LivingEntity.maxUpStep` / step-up result in `Entity.collide`              | Step, ReverseStep                |
| `PoseEvent`                                                    | `setPose` in `Player.updatePlayerPose`                                               | NoPose                           |
| `GlideStartEvent`                                              | after the glide check in `LocalPlayer.aiStep`, can start gliding                     | ElytraRecast                     |
| `ElytraRotationEvent`                                          | rotation in `LivingEntity.updateFallFlyingMovement`                                  | ElytraTarget                     |
| `FireworkBoostEvent`                                           | boost in `FireworkRocketEntity.tick`                                                 | ExtendedFirework                 |
| `RiptideEvent`                                                 | `player.push` in `TridentItem.releaseUsing`                                          | TridentBoost                     |
| `PitchLimitEvent`                                              | pitch clamps in `Entity.turn`                                                        | NoPitchLimit                     |
| `MountSaddleEvent`                                             | return of `Mob.isSaddled` for the local player's mount                               | EntityControl                    |

#### Camera, render and UI

| Event                                          | Fired from                                                                               | For                                                       |
|------------------------------------------------|------------------------------------------------------------------------------------------|-----------------------------------------------------------|
| `ScreenOpenEvent`                              | `Gui.setScreen`, cancellable or replaceable                                              | InventoryMove, AutoRespawn                                |
| `PerspectiveEvent`                             | return of `Options.getCameraType`, *hot*                                                 | AutoF5, FreeCam, FreeLook                                 |
| `ViewBobEvent` (WORLD/HAND)                    | `bobView` calls in `GameRenderer`, cancellable, writable amplitude                       | NoBob, DankBobbing, Tracers                               |
| `SwingEvent`                                   | `SwingState.startIfAble` in `LivingEntity.swing`, cancellable, writable duration         | NoSwing, Animations                                       |
| `FogEvent`                                     | return of `FogRenderer.setupFog`, writable `FogData`                                     | AntiBlind, CustomAmbience                                 |
| `FogEnvironmentEvent`                          | `FogEnvironment.isApplicable` in `FogRenderer`, *hot*                                    | AntiBlind (blindness, darkness, water, lava, powder snow) |
| `EnvironmentAttributeEvent`                    | return of the camera's `EnvironmentAttributeProbe.getValue`, *hot*                       | CustomAmbience (sky, fog color, sun)                      |
| `WorldTimeEvent`                               | return of the client clocks' `totalTicks`, *hot*                                         | CustomAmbience (time)                                     |
| `BlockOutlineEvent`                            | `LevelRenderer.submitBlockOutline`, cancellable, color and width                         | BlockOutline                                              |
| `AspectRatioEvent` (WORLD/HAND)                | perspective setup in `Camera.update` / `GameRenderer.render3dHud`                        | Aspect                                                    |
| `SkinEvent`                                    | return of `PlayerInfo.getSkin`, *hot*                                                    | SkinChanger                                               |
| `EntityInterpolationEvent`                     | `InterpolationHandler.interpolateTo` in `Entity.moveOrInterpolateTo`, cancellable, *hot* | NoInterpolation                                           |
| `ItemModelSubmitEvent`                         | `ItemStackRenderState.submit`, cancellable, *hot*                                        | ItemChams                                                 |
| `ChatReceiveEvent`                             | `ChatComponent.addMessage`, cancellable, writable text                                   | BetterChat, filters                                       |
| `ChatHistoryLimitEvent`                        | the 100 message limit in `ChatComponent`                                                 | BetterChat                                                |
| `ContainerClickEvent` / `ContainerScrollEvent` | `AbstractContainerScreen.slotClicked` / `mouseScrolled`, cancellable                     | ItemScroller, BetterInventory                             |
| `EditBoxTextEvent`                             | return of `EditBox.applyFormat` while drawing                                            | TextFieldProtect                                          |
| `ServerConnectEvent`                           | `ConnectScreen.startConnecting`, cancellable                                             | AutoReconnect                                             |

#### Timer and misc

| Event                   | Fired from                                                                   | For                                    |
|-------------------------|------------------------------------------------------------------------------|----------------------------------------|
| `TimerEvent`            | return of `Minecraft.getTickTargetMillis`, speed multiplier                  | Timer                                  |
| `ClientTicksEvent`      | ticks due in `Minecraft.runTick`, writable                                   | TickBase                               |
| `EffectEvent`           | return of `LivingEntity.hasEffect` / `getEffect` for the local player, *hot* | AntiLevitation, PotionSpoof, AntiBlind |
| `ReducedDebugInfoEvent` | return of `Minecraft.showOnlyReducedInfo`                                    | AntiReducedDebugInfo                   |

### Accessors

Private vanilla state used by these hooks, in [`dev.cheat.client.mixin`](src/main/java/dev/cheat/client/mixin). Cast the
vanilla object to the interface, for example `((MinecraftAccessor) mc).setRightClickDelay(0)`.

| Accessor                          | Gives                                                                                           |
|-----------------------------------|-------------------------------------------------------------------------------------------------|
| `MinecraftAccessor`               | `missTime`, `rightClickDelay`, and invokers for `startAttack`, `continueAttack`, `startUseItem` |
| `MultiPlayerGameModeAccessor`     | `destroyProgress`, `destroyDelay`, `destroyBlockPos`                                            |
| `LivingEntityAccessor`            | `noJumpDelay`                                                                                   |
| `KeyMappingAccessor`              | `clickCount` (pending clicks of a key binding)                                                  |
| `ClientInputAccessor`             | the movement vector of `ClientInput`                                                            |
| `ChatComponentAccessor`           | the chat messages and lines, and `refreshTrimmedMessages`                                       |
| `AbstractContainerScreenAccessor` | `hoveredSlot`, and an invoker for `slotClicked`                                                 |
| `LocalPlayerAccessor`             | `itemUseSpeedMultiplier`, `modifyInputSpeedForSquareMovement`                                   |

### One player tick

The movement events fire in this order (each event class documents its timing):

1. `LocalPlayer.aiStep`: `input.tick()` reads the keys into `input.getMoveVector()`, then `MoveKeysEvent` can
   change them.
2. `SprintEvent` START, then STOP while sprinting.
3. `GlideStartEvent`, after vanilla's jump-to-glide check.
4. `LivingEntity.aiStep` calls `applyInput()`: vanilla applies the 0.98 factor and the item-use and sneak
   slowdowns, then `MoveInputEvent` fires.
5. Jump: `JumpGroundEvent` for the ground check, then `JumpEvent` PRE, `MoveYawEvent` JUMP for the sprint-jump
   boost (only when sprinting) and `JumpEvent` POST.
6. `travel()`: `FluidTravelEvent`, `MoveYawEvent` MOVE for the movement direction, `BlockPhysicsEvent` FRICTION,
   then `Entity.move`: `PlayerMoveEvent`, `EdgeBackOffEvent`, `BlockCollisionEvent` for each block collided with,
   `StepHeightEvent` / `StepEvent`, `BlockPhysicsEvent` SPEED_FACTOR. Blocks entered fire `StuckInBlockEvent`.
7. Later in `Minecraft.tick`, `sendChanges()` fires `MotionEvent` PRE/POST and sends the keys of step 1.

## Adding a module

```java
public final class Fly extends Module {
    private final NumberSetting speed = number("Speed", 1, 0.1, 5, 0.1);
    private final ModeSetting mode = mode("Mode", "Vanilla", "Vanilla", "Glide");
    private final BooleanSetting glideFast = bool("Fast glide", false).visibleIf(() -> mode.is("Glide"));

    public Fly() {
        super("Fly", "Lets you fly.", Category.MOVEMENT);
    }

    @Subscribe
    private void onTick(PlayerTickEvent event) {
        // ...
    }

    @Override
    protected void onDisable() {
        // called outside of a world too: null-check mc.player
    }
}
```

Then register it in `ModuleManager.registerDefaults()`. It appears in the GUI, the config and the commands
automatically. The bundled modules double as examples:

- `Sprint` uses `PlayerTickEvent` and `SprintEvent`.
- `NoFall` uses `MotionEvent`.
- `Velocity` uses packets, modes, `visibleIf` and threading.
- `ESP` uses `Render3DEvent`.
- `HUD` uses `Render2DEvent`.

## Adding a hook

1. Add a mixin class to `src/main/java/dev/cheat/client/mixin/` and list it in `cheat.mixins.json`.
2. Use `@Inject` (HEAD, RETURN, before an invoke), or MixinExtras (`@ModifyReturnValue`, `@ModifyExpressionValue`,
   `@WrapOperation`, `@WrapMethod`) when a value must change. Cancel with `ci.cancel()`. Give the full descriptor when
   the target method is overloaded.
3. Post your event from the handler, after checking `Client.isReady()`. Prefix handlers and `@Unique` members with
   `cheat$`.
4. Reach private members with `@Accessor` / `@Invoker` (see `LocalPlayerAccessor`), not reflection.

Use `genSources` to read the vanilla code and find method names.

## Notes

- The title screen shows "Minecraft 26.3 (Modded)" because the game runs with Fabric.
- `runClient` uses an offline account, so it works in singleplayer and on offline-mode servers. For online servers,
  use `runClientOnline`, or `installMod` and the Fabric profile in the official launcher.
- Using a client like this on servers that forbid it can get your account banned.
