package com.aegisvision.cctv;

import atlantafx.base.theme.PrimerLight;
import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.util.Objects;

public final class CctvApplication extends Application {
    private DashboardView dashboard;

    @Override
    public void start(Stage stage) {
        Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());

        dashboard = new DashboardView();
        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        double initialWidth = Math.min(1200, screen.getWidth() * 0.88);
        double initialHeight = Math.min(780, screen.getHeight() * 0.88);
        Scene scene = new Scene(dashboard, initialWidth, initialHeight);
        scene.getStylesheets().add(Objects.requireNonNull(
                CctvApplication.class.getResource("/com/aegisvision/cctv/dashboard.css"),
                "Missing dashboard.css resource").toExternalForm());

        stage.setTitle("CraftView | Advanced AI Surveillance System");
        stage.setMinWidth(Math.min(720, screen.getWidth()));
        stage.setMinHeight(Math.min(520, screen.getHeight()));
        stage.setResizable(true);
        for (int size : new int[]{16, 20, 24, 32, 40, 48, 64, 128, 256}) {
            stage.getIcons().add(new Image(Objects.requireNonNull(CctvApplication.class.getResource(
                    "/com/aegisvision/cctv/icons/app/CraftView-AppIcon-" + size + ".png"),
                    "Missing CraftView application icon at " + size + "px").toExternalForm()));
        }
        stage.setScene(scene);
        stage.show();
        stage.centerOnScreen();
    }

    @Override
    public void stop() {
        if (dashboard != null) {
            dashboard.dispose();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
