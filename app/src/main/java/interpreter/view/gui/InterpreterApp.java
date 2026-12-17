package interpreter.view.gui;

import javafx.application.Application;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.util.Objects;

public class InterpreterApp extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        String css = Objects.requireNonNull(getClass().getResource("style.css")).toExternalForm();
        Window.getWindows().addListener((ListChangeListener<Window>) c -> {
            while (c.next())
                for (Window w : c.getAddedSubList())
                    if (w.getScene() != null) w.getScene().getStylesheets().add(css);
        });

        var loader = new FXMLLoader(InterpreterApp.class.getResource("select-program.fxml"));
        stage.setScene(new Scene(loader.load()));
        stage.setTitle("Toy interpreter – select a program");
        stage.show();
    }
}
