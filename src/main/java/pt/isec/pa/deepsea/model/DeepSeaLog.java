package pt.isec.pa.deepsea.model;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Singleton responsável pelo registo de eventos do jogo.
 */
public class DeepSeaLog implements Serializable {

    private static final long serialVersionUID = 1L;
    private static DeepSeaLog instance;

    private final List<String> logMessages = new ArrayList<>();
    private final transient java.beans.PropertyChangeSupport pcs =
            new java.beans.PropertyChangeSupport(this);

    private DeepSeaLog() {}

    public void addPropertyChangeListener(java.beans.PropertyChangeListener l) {
        pcs.addPropertyChangeListener(l);
    }

    /**
     * Retorna a instância única do log.
     */
    public static DeepSeaLog getInstance() {
        if (instance == null) {
            instance = new DeepSeaLog();
        }
        return instance;
    }

    /**
     * Adiciona uma mensagem com timestamp ao log.
     * @param msg Mensagem a registar
     */
    public void log(String msg) {
        String time = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String entry = "[" + time + "] " + msg;
        logMessages.add(entry);
        pcs.firePropertyChange("log", null, entry);
    }

    /**
     * Retorna cópia defensiva das mensagens do log.
     */
    public List<String> getLogMessages() {
        return new ArrayList<>(logMessages);
    }

    /**
     * Grava o log para um ficheiro de texto no caminho indicado.
     * @param filename Caminho destino do ficheiro
     */
    public void saveToFile(String filename) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            for (String m : logMessages) {
                pw.println(m);
            }
        }
    }

    /**
     * Limpa todas as mensagens do log.
     */
    public void clear() {
        logMessages.clear();
        pcs.firePropertyChange("log", null, null);
    }
}
