/*
 * POO 2026/27 - Trabalho Pratico T04 "Os meus filmes" - interface grafica (JavaFX)
 * Grupo G04
 *   nº 54321 - Maria Terrinha
 *   nº 54113 - João Belo
 *   nº 54542 - Rodrigo Quadrado
 *   nº 53715 - Afonso Dinis
 */
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainFX extends Application {
    public void start(Stage stage) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("Janela.fxml"));   // desenhada no Scene Builder
        stage.setTitle("Os meus filmes - G04");
        stage.setScene(new Scene(root));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
