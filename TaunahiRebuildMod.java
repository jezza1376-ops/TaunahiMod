package com.example;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.FishingRodItem;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.awt.*;
import java.awt.event.InputEvent;
import java.util.Random;

public class TaunahiRebuildMod implements ClientModInitializer {
    private static KeyBinding openGuiKey;

    @Override
    public void onInitializeClient() {
        QuickFishing.register();
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.taunahi.open_gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_BRACKET, "category.taunahi"));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (openGuiKey.wasPressed()) client.setScreen(new TaunahiScreen());
        });
    }
}

class TaunahiScreen extends Screen {
    protected TaunahiScreen() { super(Text.literal("Taunahi Rebuild")); }
    @Override protected void init() {
        this.addDrawableChild(ButtonWidget.builder(Text.literal("🎣 Quick Fishing"), button -> {
            QuickFishing.toggle();
            button.setMessage(Text.literal(QuickFishing.isActive() ? "🎣 Quick Fishing (ACTIVE)" : "🎣 Quick Fishing"));
        }).dimensions(this.width/2 - 125, this.height/2 - 80, 250, 30).build());
        this.addDrawableChild(ButtonWidget.builder(Text.literal("✕ Close"), button -> this.close()).dimensions(this.width/2 + 140, this.height/2 + 160, 30, 30).build());
    }
    @Override public void render(net.minecraft.client.gui.DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, new Color(0, 0, 0, 180).getRGB());
        context.fill(this.width/2 - 175, this.height/2 - 225, this.width/2 + 175, this.height/2 + 225, new Color(30, 30, 40, 220).getRGB());
        context.fillGradient(this.width/2 - 175, this.height/2 - 225, this.width/2 + 175, this.height/2 - 165, new Color(120, 80, 255).getRGB(), new Color(70, 40, 200).getRGB());
        context.drawTextWithShadow(this.textRenderer, "Taunahi Rebuild", this.width/2 - 60, this.height/2 - 205, 0xFFFFFF);
        context.drawTextWithShadow(this.textRenderer, QuickFishing.isActive() ? "§aACTIVE" : "§cINACTIVE", this.width/2 - 60, this.height/2 - 120, 0xAAAAAA);
        super.render(context, mouseX, mouseY, delta);
    }
    @Override public boolean shouldPause() { return false; }
}

class HumanizedInput {
    private static Random rand = new Random();
    private static Robot robot;

    static {
        try { robot = new Robot(); } catch (AWTException e) {}
    }

    public static void clickMouse(boolean leftClick) {
        try { Thread.sleep(150 + rand.nextInt(200)); } catch (Exception ignored) {}
        if (robot != null) {
            robot.mousePress(leftClick ? InputEvent.BUTTON1_DOWN_MASK : InputEvent.BUTTON3_DOWN_MASK);
            try { Thread.sleep(10 + rand.nextInt(20)); } catch (Exception ignored) {}
            robot.mouseRelease(leftClick ? InputEvent.BUTTON1_DOWN_MASK : InputEvent.BUTTON3_DOWN_MASK);
        }
    }

    public static void antiAfkJitter() {
        try {
            Point p = MouseInfo.getPointerInfo().getLocation();
            if (robot != null) robot.mouseMove(p.x + rand.nextInt(6) - 3, p.y + rand.nextInt(6) - 3);
        } catch (Exception ignored) {}
    }

    public static void randomDelay(int min, int max) { try { Thread.sleep(min + rand.nextInt(max - min)); } catch (Exception ignored) {} }
}

class QuickFishing {
    private static MinecraftClient mc = MinecraftClient.getInstance();
    private static Random rand = new Random();
    private static boolean active = false;
    private static long lastCast = 0;
    private static int tickCount = 0;
    private static long lastJitter = 0;

    public static void register() { ClientTickEvents.END_CLIENT_TICK.register(client -> { if (client.player != null && active) tick(client.player); }); }
    public static void toggle() { active = !active; if (mc.player != null) mc.player.sendMessage(Text.literal("§a[Fishing] " + (active ? "Enabled" : "Disabled")), false); }
    public static boolean isActive() { return active; }

    private static void tick(ClientPlayerEntity p) {
        if (System.currentTimeMillis() - lastJitter > 20000 + rand.nextInt(20000)) { HumanizedInput.antiAfkJitter(); lastJitter = System.currentTimeMillis(); }
        if (!(p.getMainHandStack().getItem() instanceof FishingRodItem)) { p.sendMessage(Text.literal("§cNo rod!"), false); active = false; return; }
        
        if (p.fishHook == null) {
            tickCount = 0;
            if (System.currentTimeMillis() - lastCast > 250 + rand.nextInt(300)) {
                HumanizedInput.randomDelay(150, 400);
                HumanizedInput.clickMouse(false);
                lastCast = System.currentTimeMillis();
            }
            return;
        }
        
        FishingBobberEntity bobber = p.fishHook;
        if (tickCount > 10 && bobber.getVelocity().y < -0.08) {
            if (System.currentTimeMillis() - lastCast > 100 + rand.nextInt(200)) {
                HumanizedInput.clickMouse(false);
                lastCast = System.currentTimeMillis();
                tickCount = 0;
                HumanizedInput.randomDelay(100, 400);
                return;
            }
        }
        tickCount++;
    }
}