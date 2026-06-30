package mn.battleship;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        stage.setTitle("Battleship JavaFX");
        showMainMenu();
        stage.show();
    }

    public static void setScene(String fxml, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("/mn/battleship/" + fxml));
            Scene scene = new Scene(loader.load(), 1100, 720);
            primaryStage.setTitle(title);
            primaryStage.setScene(scene);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void showMainMenu() {
        setScene("main-menu.fxml", "Battleship - Main Menu");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
