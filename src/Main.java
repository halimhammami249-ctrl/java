import javafx.application.Application;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class Main extends Application {

    private Client client;

    // MESSAGE CONTAINER
    public static VBox messagesBox;

    @Override
    public void start(Stage stage) {

        // ================= LOGIN UI =================

        Label title = new Label("🔥 CHAT APP");

        title.setStyle(
                "-fx-font-size:28px;" +
                "-fx-font-weight:bold;" +
                "-fx-text-fill:white;"
        );

        TextField user = new TextField();
        user.setPromptText("Username");
        user.setMaxWidth(250);

        PasswordField pass = new PasswordField();
        pass.setPromptText("Password");
        pass.setMaxWidth(250);

        Label status = new Label();
        status.setStyle("-fx-text-fill:white;");

        Button login = new Button("Login");
        Button register = new Button("Register");

        login.setPrefWidth(120);
        register.setPrefWidth(120);

        login.setStyle(
                "-fx-background-color:#5865F2;" +
                "-fx-text-fill:white;" +
                "-fx-font-weight:bold;" +
                "-fx-background-radius:8;"
        );

        register.setStyle(
                "-fx-background-color:#10b981;" +
                "-fx-text-fill:white;" +
                "-fx-font-weight:bold;" +
                "-fx-background-radius:8;"
        );

        HBox buttons =
                new HBox(10, login, register);

        buttons.setAlignment(Pos.CENTER);

        VBox loginBox =
                new VBox(
                        15,
                        title,
                        user,
                        pass,
                        buttons,
                        status
                );

        loginBox.setAlignment(Pos.CENTER);

        loginBox.setPadding(new Insets(30));

        loginBox.setMaxWidth(350);

        loginBox.setStyle(
                "-fx-background-color:#1f2937;" +
                "-fx-background-radius:15;"
        );

        // ================= MESSAGES =================

        messagesBox = new VBox(10);

        messagesBox.setPadding(
                new Insets(15)
        );

        ScrollPane scrollPane =
                new ScrollPane(messagesBox);

        scrollPane.setFitToWidth(true);

        scrollPane.setStyle(
                "-fx-background:#111827;" +
                "-fx-background-color:#111827;"
        );

        VBox.setVgrow(
                scrollPane,
                Priority.ALWAYS
        );

        ChatReceiver.messagesBox =
                messagesBox;

        ChatReceiver.scrollPane =
                scrollPane;

        // ================= USERS =================

        Label onlineLabel =
                new Label("🟢 Online Users");

        onlineLabel.setStyle(
                "-fx-text-fill:white;" +
                "-fx-font-size:16px;" +
                "-fx-font-weight:bold;"
        );

        ListView<String> usersList =
                new ListView<>();

        usersList.setPrefWidth(180);

        usersList.setStyle(
                "-fx-control-inner-background:#1f2937;" +
                "-fx-background-color:#1f2937;" +
                "-fx-text-fill:white;"
        );

        ChatReceiver.usersList =
                usersList;

        VBox usersPanel =
                new VBox(
                        10,
                        onlineLabel,
                        usersList
                );

        usersPanel.setPadding(
                new Insets(10)
        );

        usersPanel.setStyle(
                "-fx-background-color:#1f2937;" +
                "-fx-background-radius:10;"
        );

        // ================= INPUT =================

        TextField msg =
                new TextField();

        msg.setPromptText(
                "Type a message..."
        );

        msg.setStyle(
                "-fx-background-color:#1f2937;" +
                "-fx-text-fill:white;" +
                "-fx-background-radius:10;" +
                "-fx-padding:10;"
        );

        Button send =
                new Button("Send");

        send.setStyle(
                "-fx-background-color:#5865F2;" +
                "-fx-text-fill:white;" +
                "-fx-font-weight:bold;" +
                "-fx-background-radius:10;"
        );

        send.setPrefWidth(100);

        HBox inputBox =
                new HBox(10, msg, send);

        inputBox.setAlignment(Pos.CENTER);

        HBox.setHgrow(
                msg,
                Priority.ALWAYS
        );

        // ================= CHAT AREA =================

        VBox chatArea =
                new VBox(
                        10,
                        scrollPane,
                        inputBox
                );

        VBox.setVgrow(
                scrollPane,
                Priority.ALWAYS
        );

        // ================= MAIN LAYOUT =================

        HBox chatLayout =
                new HBox(
                        15,
                        chatArea,
                        usersPanel
                );

        chatLayout.setPadding(
                new Insets(15)
        );

        chatLayout.setVisible(false);

        HBox.setHgrow(
                chatArea,
                Priority.ALWAYS
        );

        // ================= ROOT =================

        StackPane root =
                new StackPane();

        root.setStyle(
                "-fx-background-color:#0f172a;"
        );

        root.getChildren().addAll(
                chatLayout,
                loginBox
        );

        Scene scene =
                new Scene(root, 1000, 650);

        // ================= REGISTER =================

        register.setOnAction(e -> {

            String username =
                    user.getText().trim();

            String password =
                    pass.getText().trim();

            if (username.isEmpty()
                    || password.isEmpty()) {

                status.setText(
                        "❌ Fill all fields"
                );

                return;
            }

            boolean ok =
                    Auth.register(
                            username,
                            password
                    );

            if (ok) {

                status.setText(
                        "✅ Account created"
                );

            } else {

                status.setText(
                        "❌ Username already exists"
                );
            }
        });

        // ================= LOGIN =================

        login.setOnAction(e -> {

            try {

                String username =
                        user.getText().trim();

                String password =
                        pass.getText().trim();

                if (username.isEmpty()
                        || password.isEmpty()) {

                    status.setText(
                            "❌ Fill all fields"
                    );

                    return;
                }

                boolean ok =
                        Auth.login(
                                username,
                                password
                        );

                if (!ok) {

                    status.setText(
                            "❌ Invalid credentials"
                    );

                    return;
                }

                client =
                        new Client(username);

                loginBox.setVisible(false);

                chatLayout.setVisible(true);

                stage.setTitle(
                        "Chat App - "
                                + username
                );

            } catch (Exception ex) {

                ex.printStackTrace();

                status.setText(
                        "❌ Connection error"
                );
            }
        });

        // ================= SEND =================

        send.setOnAction(e -> {

            String text =
                    msg.getText().trim();

            if (text.isEmpty()) return;

            client.send(text);

            msg.clear();
        });

        // ENTER KEY
        msg.setOnAction(e -> send.fire());

        // ================= TYPING INDICATOR =================

        msg.textProperty().addListener(
                (obs, oldText, newText) -> {

                    if (client != null) {

                        if (!newText.isEmpty()) {

                            client.send("/typing");
                        }
                    }
                }
        );

        // ================= SHOW =================

        stage.setTitle("Chat App");

        stage.setScene(scene);

        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}