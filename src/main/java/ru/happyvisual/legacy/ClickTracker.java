package ru.happyvisual.legacy;

import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayDeque;
import java.util.Deque;

public final class ClickTracker {
    private static final Deque<Long> LEFT = new ArrayDeque<Long>();
    private static final Deque<Long> RIGHT = new ArrayDeque<Long>();
    private static boolean lastLeft, lastRight;
    private ClickTracker() { }

    public static void tick(MinecraftClient client) {
        if (client == null || client.getWindow() == null) return;
        long window = client.getWindow().getHandle();
        boolean left = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_1) == GLFW.GLFW_PRESS;
        boolean right = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_2) == GLFW.GLFW_PRESS;
        long now = System.currentTimeMillis();
        if (left && !lastLeft) LEFT.addLast(now);
        if (right && !lastRight) RIGHT.addLast(now);
        lastLeft=left; lastRight=right;
        trim(LEFT, now); trim(RIGHT, now);
    }

    private static void trim(Deque<Long> values, long now) {
        while (!values.isEmpty() && now-values.peekFirst()>1000L) values.removeFirst();
    }
    public static int getLeftCps() { return LEFT.size(); }
    public static int getRightCps() { return RIGHT.size(); }
}
