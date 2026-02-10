package ru.tfg.launcher;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.FileReader;
import java.lang.reflect.Type;
import java.util.List;

public class LoginController {

    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Button playButton;
    @FXML
    private Label statusLabel;

    private List<Player> whitelist;

    @FXML
    public void initialize() {
        loadWhitelist();
        playButton.setDisable(false); // кнопка сразу активна
    }

    private void loadWhitelist() {
        try (FileReader reader = new FileReader("src/ru/tfg/launcher/whitelist.json")) {
            Type type = new TypeToken<Whitelist>() {}.getType();
            Whitelist list = new Gson().fromJson(reader, type);
            whitelist = list.players;
        } catch (Exception e) {
            statusLabel.setText("Ошибка загрузки whitelist");
            statusLabel.setStyle("-fx-text-fill: red;");
            e.printStackTrace();
        }
    }

    @FXML
    public void onLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (whitelist == null || whitelist.isEmpty()) {
            statusLabel.setText("Whitelist пустой или не загружен");
            statusLabel.setStyle("-fx-text-fill: red;");
            return;
        }

        boolean ok = whitelist.stream()
                .anyMatch(p -> p.username.equals(username) && p.password.equals(password));

        if (ok) {
            statusLabel.setText("Доступ разрешен!");
            statusLabel.setStyle("-fx-text-fill: green;");
            Launcher.launchMinecraft(username);
        } else {
            statusLabel.setText("Неверный логин или пароль");
            statusLabel.setStyle("-fx-text-fill: red;");
        }
    }

    static class Whitelist {
        List<Player> players;
    }

    static class Player {
        String username;
        String password;
    }
}
