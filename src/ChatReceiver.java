import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;

public class ChatReceiver {

    public static VBox messagesBox;

    public static ScrollPane scrollPane;

    public static ListView<String> usersList;

    // typing indicator bubble
    private static HBox typingBubble;

    public static void receive(String msg) {

        Platform.runLater(() -> {

            if (msg == null) return;

            // ================= USERS LIST =================

            if (msg.startsWith("/users ")) {

                if (usersList == null) return;

                String data =
                        msg.replace("/users ", "")
                                .trim();

                if (data.isEmpty()) {

                    usersList.getItems().clear();

                    return;
                }

                String[] users =
                        data.split(",");

                usersList.getItems().setAll(users);

                return;
            }

            // ================= MESSAGE =================

            Label message =
                    new Label(msg);

            message.setWrapText(true);

            message.setMaxWidth(500);

            message.setPadding(
                    new Insets(10)
            );

            HBox bubble =
                    new HBox(message);

            bubble.setPadding(
                    new Insets(5)
            );

            // ================= PRIVATE =================

            if (msg.contains("🔒 PM")) {

                bubble.setAlignment(
                        Pos.CENTER_RIGHT
                );

                message.setStyle(
                        "-fx-background-color:#f59e0b;" +
                        "-fx-text-fill:white;" +
                        "-fx-font-size:14px;" +
                        "-fx-background-radius:15;" +
                        "-fx-padding:10;"
                );
            }

            // ================= TYPING INDICATOR =================

            else if (msg.startsWith("✍")) {

                // remove previous typing bubble
                if (typingBubble != null) {
                    messagesBox.getChildren()
                            .remove(typingBubble);
                }

                bubble.setAlignment(
                        Pos.CENTER_LEFT
                );

                message.setStyle(
                        "-fx-background-color:#1e293b;" +
                        "-fx-text-fill:#cbd5e1;" +
                        "-fx-font-style:italic;" +
                        "-fx-font-size:13px;" +
                        "-fx-background-radius:15;" +
                        "-fx-padding:8;"
                );

                typingBubble = bubble;

                messagesBox.getChildren()
                        .add(bubble);

                scrollPane.layout();

                scrollPane.setVvalue(1.0);

                // auto remove
                PauseTransition pause =
                        new PauseTransition(
                                Duration.seconds(1.5)
                        );

                pause.setOnFinished(e -> {

                    messagesBox.getChildren()
                            .remove(bubble);
                });

                pause.play();

                return;
            }

            // ================= SEEN =================

            else if (msg.startsWith("👁")) {

                bubble.setAlignment(
                        Pos.CENTER_RIGHT
                );

                message.setStyle(
                        "-fx-background-color:transparent;" +
                        "-fx-text-fill:#9ca3af;" +
                        "-fx-font-size:11px;"
                );
            }

            // ================= JOIN =================

            else if (msg.contains("joined")) {

                bubble.setAlignment(
                        Pos.CENTER
                );

                message.setStyle(
                        "-fx-background-color:#10b981;" +
                        "-fx-text-fill:white;" +
                        "-fx-font-size:13px;" +
                        "-fx-background-radius:15;" +
                        "-fx-padding:8;"
                );
            }

            // ================= LEFT =================

            else if (msg.contains("left")) {

                bubble.setAlignment(
                        Pos.CENTER
                );

                message.setStyle(
                        "-fx-background-color:#ef4444;" +
                        "-fx-text-fill:white;" +
                        "-fx-font-size:13px;" +
                        "-fx-background-radius:15;" +
                        "-fx-padding:8;"
                );
            }

            // ================= ERROR =================

            else if (msg.startsWith("❌")) {

                bubble.setAlignment(
                        Pos.CENTER
                );

                message.setStyle(
                        "-fx-background-color:#dc2626;" +
                        "-fx-text-fill:white;" +
                        "-fx-font-size:13px;" +
                        "-fx-background-radius:15;" +
                        "-fx-padding:8;"
                );
            }

            // ================= NORMAL =================

            else {

                bubble.setAlignment(
                        Pos.CENTER_LEFT
                );

                message.setStyle(
                        "-fx-background-color:#374151;" +
                        "-fx-text-fill:white;" +
                        "-fx-font-size:14px;" +
                        "-fx-background-radius:15;" +
                        "-fx-padding:10;"
                );
            }

            messagesBox.getChildren().add(bubble);

            scrollPane.layout();

            scrollPane.setVvalue(1.0);
        });
    }
}