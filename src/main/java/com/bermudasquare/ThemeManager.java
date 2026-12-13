package com.bermudasquare;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.layout.Region;
import javafx.util.Duration;

/** Shared v16 theme helper. Attach a theme to each Scene after loading bermuda.css. */
public final class ThemeManager {
    public enum Theme {
        CRIMSON_CYAN("theme-crimson-cyan", "Crimson + Cyan"),
        BLACK_CRIMSON("theme-black-crimson", "Black + Crimson"),
        PURPLE_EMERALD("theme-purple-emerald", "Purple + Emerald");

        private final String styleClass;
        private final String label;
        Theme(String styleClass, String label) { this.styleClass = styleClass; this.label = label; }
        public String styleClass() { return styleClass; }
        @Override public String toString() { return label; }
    }

    private ThemeManager() {}

    public static void apply(Scene scene, Theme theme) {
        if (scene == null || scene.getRoot() == null || theme == null) return;
        scene.getRoot().getStyleClass().removeIf(s -> s.startsWith("theme-"));
        scene.getRoot().getStyleClass().add(theme.styleClass());
    }

    /** Subtle entrance animation for cards/panels; callers may retain and stop the returned animation. */
    public static FadeTransition fadeIn(Node node) {
        FadeTransition transition = new FadeTransition(Duration.millis(260), node);
        transition.setFromValue(0.0);
        transition.setToValue(1.0);
        transition.setInterpolator(Interpolator.EASE_OUT);
        transition.play();
        return transition;
    }

    /** Adds a gentle animated opacity pulse to a neon edge panel. Stop it when the panel is disposed. */
    public static Animation pulseGlow(Region region) {
        if (region == null) return null;
        Timeline pulse = new Timeline(
            new KeyFrame(Duration.ZERO, new KeyValue(region.opacityProperty(), 0.88)),
            new KeyFrame(Duration.millis(1100), new KeyValue(region.opacityProperty(), 1.0)),
            new KeyFrame(Duration.millis(2200), new KeyValue(region.opacityProperty(), 0.88))
        );
        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.setAutoReverse(false);
        pulse.play();
        return pulse;
    }
}
