package com.leclowndu93150.controllableextrawheel;

import com.mrcrayfish.controllable.client.RadialMenuHandler;

import java.util.ArrayList;
import java.util.List;

public class WheelManager {

    private static final List<ExtraRadialMenuHandler> wheels = new ArrayList<>();
    private static boolean initialized;

    public static void init() {
        if (initialized) return;
        int count = ModConfig.getExtraWheelCount();
        for (int i = 0; i < count; i++) {
            wheels.add(new ExtraRadialMenuHandler(i));
        }
        initialized = true;
    }

    public static List<ExtraRadialMenuHandler> getWheels() {
        return wheels;
    }

    public static ExtraRadialMenuHandler getWheel(int index) {
        return wheels.get(index);
    }

    public static int getWheelCount() {
        return wheels.size();
    }

    public static boolean isAnyExtraWheelVisible() {
        for (ExtraRadialMenuHandler wheel : wheels) {
            if (wheel.isVisible()) return true;
        }
        return false;
    }

    public static boolean isOriginalWheelReallyVisible() {
        return RadialMenuHandler.instance().isVisible() && !isAnyExtraWheelVisible();
    }

    public static int getActiveWheelIndex() {
        for (int i = 0; i < wheels.size(); i++) {
            if (wheels.get(i).isVisible()) return i;
        }
        if (isOriginalWheelReallyVisible()) return -1;
        return -2;
    }

    public static boolean isAnyWheelVisible() {
        return isOriginalWheelReallyVisible() || isAnyExtraWheelVisible();
    }

    public static void switchToWheel(int targetIndex) {
        if (isOriginalWheelReallyVisible()) {
            RadialMenuHandler.instance().setVisibility(false);
            RadialMenuHandler.instance().clearAnimation();
        }
        for (ExtraRadialMenuHandler wheel : wheels) {
            if (wheel.isVisible()) {
                wheel.setVisibility(false);
                wheel.clearAnimation();
            }
        }

        if (targetIndex == -1) {
            RadialMenuHandler.instance().interact();
        } else if (targetIndex >= 0 && targetIndex < wheels.size()) {
            wheels.get(targetIndex).interact();
        }
    }

    public static void cycleNext() {
        int current = getActiveWheelIndex();
        int next = current + 1;
        if (next >= wheels.size()) {
            next = -1;
        }
        switchToWheel(next);
    }

    public static void cyclePrev() {
        int current = getActiveWheelIndex();
        int prev = current - 1;
        if (prev < -1) {
            prev = wheels.size() - 1;
        }
        switchToWheel(prev);
    }

    public static String buildSwitchHint(int currentExtraIndex) {
        StringBuilder sb = new StringBuilder();
        sb.append("[LT] Prev  [RT] Next  |  ");
        sb.append("Wheel 1");
        if (currentExtraIndex == -1) sb.append("*");
        for (int i = 0; i < wheels.size(); i++) {
            sb.append("  Wheel ").append(i + 2);
            if (i == currentExtraIndex) sb.append("*");
        }
        return sb.toString();
    }
}
