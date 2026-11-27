import java.io.IOException;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class AccountView {

    public static void show(Stage stage) throws IOException {
        Parent root = FXMLLoader.load(AccountView.class.getResource("AccountView.fxml"));
        stage.setTitle("Banking System - Accounts");
        stage.setScene(new Scene(root));
        stage.show();
    }
}
