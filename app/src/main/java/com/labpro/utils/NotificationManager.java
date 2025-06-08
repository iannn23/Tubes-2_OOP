package com.labpro.utils;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

public class NotificationManager {
    
    // Counter untuk notifikasi aktif
    private static final AtomicInteger activeNotifications = new AtomicInteger(0);
    private static final int MAX_NOTIFICATIONS = 5;
    private static final Duration NOTIFICATION_DURATION = Duration.seconds(5);
    private static final Duration FADE_DURATION = Duration.millis(300);
    
    /**
     * Enum untuk tipe notifikasi
     */
    public enum NotificationType {
        INFO("#4A90E2", "[i]"),
        SUCCESS("#4CAF50", "[✓]"),
        WARNING("#FF9800", "[!]"),
        ERROR("#F44336", "[X]"),
        PARCEL("#4A90E2", "[P]");
        
        private final String color;
        private final String icon;
        
        NotificationType(String color, String icon) {
            this.color = color;
            this.icon = icon;
        }
        
        public String getColor() { return color; }
        public String getIcon() { return icon; }
    }
    
    /**
     * Tampilkan notifikasi dengan tipe tertentu
     * 
     * @param container 
     * @param message 
     * @param type 
     */

    public static void showNotification(VBox container, String message, NotificationType type) {
        showNotification(container, message, type, NOTIFICATION_DURATION);
    }
    
    /**
     * Tampilkan notifikasi untuk durasi tertentu
     * 
     * @param container 
     * @param message 
     * @param type 
     * @param duration 
     */
    public static void showNotification(VBox container, String message, NotificationType type, Duration duration) {
        if (container == null) {
            System.err.println("Container notifikasi null!");
            return;
        }
        
        // Batasi jumlah notifikasi aktif
        if (activeNotifications.get() >= MAX_NOTIFICATIONS) {
            removeOldestNotification(container);
        }
        
        VBox notification = createNotificationBox(message, type);
        
        container.getChildren().add(0, notification);
        activeNotifications.incrementAndGet();
        
        playEntranceAnimation(notification);
        
        scheduleRemoval(container, notification, duration);
    }
    
    // Tampilkan notifikasi parsel
    public static void showParcelNotification(VBox container, String kurirNama, int jumlahParsel) {
        String message;
        if (jumlahParsel == 1) {
            message = "Pengiriman baru ditugaskan!\nKurir: " + kurirNama;
        } else {
            message = jumlahParsel + " Pengiriman baru ditugaskan!\nKurir: " + kurirNama;
        }
        
        showNotification(container, message, NotificationType.PARCEL, Duration.seconds(7));
    }
    
    private static VBox createNotificationBox(String message, NotificationType type) {
        VBox notification = new VBox();
        notification.setAlignment(Pos.CENTER);
        notification.setSpacing(5);
        notification.setPrefWidth(200);
        notification.setMaxWidth(220);
        
        String baseStyle = String.format(
            "-fx-background-color: %s; " +
            "-fx-background-radius: 12; " +
            "-fx-padding: 15; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0.5, 0, 3);",
            type.getColor()
        );
        notification.setStyle(baseStyle);
        
        Label icon = new Label(type.getIcon());
        icon.setStyle("-fx-font-size: 20; -fx-text-fill: white;");
        
        // Message text
        Label text = new Label(message);
        text.setStyle("-fx-font-size: 12; -fx-text-fill: white; -fx-text-alignment: center;");
        text.setWrapText(true);
        text.setMaxWidth(180);
        
        // Timestamp
        Label timestamp = new Label(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
        timestamp.setStyle("-fx-font-size: 10; -fx-text-fill: #E8E8E8;");
        
        notification.getChildren().addAll(icon, text, timestamp);
        
        notification.setOnMouseEntered(e -> {
            ScaleTransition scale = new ScaleTransition(Duration.millis(100), notification);
            scale.setToX(1.05);
            scale.setToY(1.05);
            scale.play();
        });
        
        notification.setOnMouseExited(e -> {
            ScaleTransition scale = new ScaleTransition(Duration.millis(100), notification);
            scale.setToX(1.0);
            scale.setToY(1.0);
            scale.play();
        });
        
        // Click to dismiss
        notification.setOnMouseClicked(e -> {
            removeNotification(notification.getParent(), notification);
        });
        
        return notification;
    }
    

    private static void playEntranceAnimation(VBox notification) {
        notification.setOpacity(0);
        notification.setScaleX(0.8);
        notification.setScaleY(0.8);

        FadeTransition fadeIn = new FadeTransition(FADE_DURATION, notification);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        
        ScaleTransition scaleIn = new ScaleTransition(FADE_DURATION, notification);
        scaleIn.setFromX(0.8);
        scaleIn.setFromY(0.8);
        scaleIn.setToX(1.0);
        scaleIn.setToY(1.0);
        
        fadeIn.play();
        scaleIn.play();
    }
    

    private static void scheduleRemoval(VBox container, VBox notification, Duration duration) {
        PauseTransition pause = new PauseTransition(duration);
        pause.setOnFinished(e -> removeNotification(container, notification));
        pause.play();
    }

    private static void removeNotification(Object containerObj, VBox notification) {
        if (!(containerObj instanceof VBox)) return;
        
        VBox container = (VBox) containerObj;
        
        FadeTransition fadeOut = new FadeTransition(FADE_DURATION, notification);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);
        
        ScaleTransition scaleOut = new ScaleTransition(FADE_DURATION, notification);
        scaleOut.setFromX(1.0);
        scaleOut.setFromY(1.0);
        scaleOut.setToX(0.8);
        scaleOut.setToY(0.8);
        
        fadeOut.setOnFinished(e -> {
            container.getChildren().remove(notification);
            activeNotifications.decrementAndGet();
        });
        
        fadeOut.play();
        scaleOut.play();
    }
    
    private static void removeOldestNotification(VBox container) {
        if (!container.getChildren().isEmpty()) {
            VBox oldest = (VBox) container.getChildren().get(container.getChildren().size() - 1);
            removeNotification(container, oldest);
        }
    }
    
    // Untuk menghapus semua notifikasi
    public static void clearAllNotifications(VBox container) {
        if (container != null) {
            container.getChildren().clear();
            activeNotifications.set(0);
        }
    }

    public static int getActiveNotificationCount() {
        return activeNotifications.get();
    }
}