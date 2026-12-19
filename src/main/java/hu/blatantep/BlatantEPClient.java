package hu.blatantep;

import hu.blatantep.mixin.BossBarHudAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ClientBossBar;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Set;

public class BlatantEPClient implements ClientModInitializer {
    private static KeyBinding toggleKey;
    private final Set<Integer> handled = new HashSet<>();

    @Override
    public void onInitializeClient() {
        Config.load();
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("blatantep", "main"));
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.blatantep.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, category));
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private void tick(MinecraftClient mc) {
        while (toggleKey.wasPressed()) {
            Config.enabled = !Config.enabled;
            Config.save();
            if (mc.player != null)
                mc.player.sendMessage(Text.literal("Blatant EP: " + (Config.enabled ? "BE" : "KI")), true);
        }
        if (!Config.enabled || mc.player == null || mc.world == null || mc.interactionManager == null) {
            handled.clear();
            return;
        }
        if (handled.size() > 500) handled.clear();

        PlayerEntity target = findBossBarTarget(mc);

        Vec3d aim = null;
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof EnderPearlEntity pearl)) continue;
            if (!handled.add(pearl.getId())) continue;       // már láttuk
            if (target == null) continue;
            if (!isThrownBy(mc, pearl, target)) continue;

         Vec3d pearlPos = new Vec3d(pearl.getX(), pearl.getY(), pearl.getZ());
Vec3d land = Predictor.landing(mc.world, pearlPos, pearl.getVelocity(), mc.player);
            if (land != null) aim = land.add(0, Config.aimPart.yOffset, 0);
        }

        if (aim != null) throwAt(mc, aim);
    }

    /** A bossbar szövegében szereplő játékos megkeresése. */
    private PlayerEntity findBossBarTarget(MinecraftClient mc) {
        var bars = ((BossBarHudAccessor) mc.inGameHud.getBossBarHud()).blatantep$getBossBars();
        if (bars.isEmpty()) return null;

        String myName = mc.player.getName().getString();
        PlayerEntity best = null;
        for (ClientBossBar bar : bars.values()) {
            String text = bar.getName().getString().toLowerCase();
            for (PlayerEntity p : mc.world.getPlayers()) {
                String name = p.getName().getString();
                if (name.equalsIgnoreCase(myName)) continue;
                if (text.contains(name.toLowerCase())
                        && (best == null || name.length() > best.getName().getString().length()))
                    best = p;
            }
        }
        return best;
    }

    private boolean isThrownBy(MinecraftClient mc, EnderPearlEntity pearl, PlayerEntity target) {
        Entity owner = pearl.getOwner();
        if (owner != null) return owner == target;
       Vec3d pp = new Vec3d(pearl.getX(), pearl.getY(), pearl.getZ());
Vec3d tp = new Vec3d(target.getX(), target.getY() + 1.5, target.getZ());
return pp.distanceTo(tp) < 3.0;
    }

    private void throwAt(MinecraftClient mc, Vec3d aim) {
        ClientPlayerEntity p = mc.player;
        int slot = -1;
        for (int i = 0; i < 9; i++) {
            if (p.getInventory().getStack(i).isOf(Items.ENDER_PEARL)) { slot = i; break; }
        }
        boolean offhand = p.getOffHandStack().isOf(Items.ENDER_PEARL);
        if (slot == -1 && !offhand) return;

        ItemStack pearlStack = slot != -1 ? p.getInventory().getStack(slot) : p.getOffHandStack();
        if (p.getItemCooldownManager().isCoolingDown(pearlStack)) return;

        float[] sol = Predictor.solve(p, aim);
        if (sol[2] > 3.0f) return; // túl messze / nem elérhető

        int prevSlot = p.getInventory().getSelectedSlot();
        float prevYaw = p.getYaw(), prevPitch = p.getPitch();

        Hand hand = Hand.OFF_HAND;
        if (slot != -1) { p.getInventory().setSelectedSlot(slot); hand = Hand.MAIN_HAND; }

        p.setYaw(sol[0]);
        p.setPitch(sol[1]);
        mc.interactionManager.interactItem(p, hand);

        p.setYaw(prevYaw);
        p.setPitch(prevPitch);
        p.getInventory().setSelectedSlot(prevSlot);
    }
}
