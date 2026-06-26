package pt.isec.pa.deepsea.ui;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import pt.isec.pa.deepsea.model.DeepSeaManager;

import java.io.File;

/**
 * Janela flutuante que apresenta os logs do jogo.
 * Todo o acesso ao log passa pela {@link DeepSeaManager}.
 */
public class LogWindow extends Stage {

    private final DeepSeaManager manager;
    private final TextArea logArea;

    public LogWindow(DeepSeaManager manager) {
        this.manager = manager;
        setTitle("Log do Jogo");
        setWidth(520);
        setHeight(420);

        logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setWrapText(true);
        logArea.setStyle(
                "-fx-control-inner-background: #0d0d1a; " +
                        "-fx-text-fill: #00ff88; " +
                        "-fx-font-family: 'Courier New'; " +
                        "-fx-font-size: 12;"
        );
        VBox.setVgrow(logArea, Priority.ALWAYS);

        Button btnSave = new Button("Guardar Log");
        Button btnClear = new Button("Limpar Log");

        btnSave.setOnAction(e -> {
            FileChooser fc = new FileChooser();
            fc.setTitle("Guardar Log");
            fc.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Ficheiros de texto", "*.txt")
            );
            File file = fc.showSaveDialog(this);
            if (file != null) {
                try {
                    manager.saveLogs(file);
                    new Alert(Alert.AlertType.INFORMATION,
                            "Log guardado com sucesso!").show();
                } catch (Exception ex) {
                    new Alert(Alert.AlertType.ERROR,
                            "Erro ao guardar: " + ex.getMessage()).show();
                }
            }
        });

        btnClear.setOnAction(e -> manager.clearLogs());

        ToolBar toolbar = new ToolBar(btnSave, btnClear);
        VBox root = new VBox(5, toolbar, logArea);
        root.setPadding(new Insets(5));

        setScene(new Scene(root));

        manager.addPropertyChangeListener(DeepSeaManager.PROP_STATE, _ -> update());
        manager.addPropertyChangeListener(DeepSeaManager.PROP_LOG, _ -> Platform.runLater(this::update));
        update();
    }

    public void update() {
        StringBuilder sb = new StringBuilder();
        for (String msg : manager.getLogMessages()) {
            sb.append(msg).append("\n");
        }
        logArea.setText(sb.toString());
        logArea.setScrollTop(Double.MAX_VALUE);
    }
}
