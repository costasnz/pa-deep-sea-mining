package pt.isec.pa.deepsea;

import javafx.application.Application;

/** Classe de arranque; delega no {@link MainJFX} o lançamento da aplicação. */
public class DeepSeaApp {

    public static void main(String[] args) {
        Application.launch(MainJFX.class, args);
    }
}
