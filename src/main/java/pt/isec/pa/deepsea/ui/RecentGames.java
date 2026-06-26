package pt.isec.pa.deepsea.ui;

import pt.isec.pa.deepsea.model.data.IGameConstants;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Gere a lista dos últimos jogos gravados/abertos (no máximo 5), mantendo-a
 * num ficheiro de texto persistente entre execuções.
 *
 * <p>Cada caminho fica numa linha do ficheiro. A leitura é feita com
 * {@link BufferedReader}. Sempre que a lista muda, é gravada escrevendo um
 * ficheiro temporário novo e substituindo depois o antigo (escrita atómica),
 * para o ficheiro nunca ficar a meio caso a aplicação termine durante a
 * escrita.</p>
 */
public class RecentGames {

    private static final int MAX = 5;

    private final File file;
    private final List<String> paths = new ArrayList<>();

    /** Cria o gestor e carrega a lista a partir do ficheiro persistente. */
    public RecentGames() {
        this.file = new File(IGameConstants.RECENT_FILENAME);
        load();
    }

    /** @return lista imutável dos caminhos recentes (mais recente primeiro). */
    public List<String> getPaths() {
        return List.copyOf(paths);
    }

    /**
     * Coloca um caminho no topo da lista, limita a 5 entradas e grava de
     * imediato no ficheiro.
     * @param path caminho do ficheiro de jogo
     */
    public void add(String path) {
        paths.remove(path);
        paths.add(0, path);
        while (paths.size() > MAX) paths.remove(paths.size() - 1);
        save();
    }

    private void load() {
        paths.clear();
        if (!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty() && paths.size() < MAX) {
                    paths.add(line);
                }
            }
        } catch (IOException ignored) {
            // a lista de recentes não é crítica; em caso de erro fica vazia
        }
    }

    private void save() {
        File tmp = new File(file.getAbsolutePath() + ".tmp");
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(tmp))) {
            for (String p : paths) {
                bw.write(p);
                bw.newLine();
            }
        } catch (IOException e) {
            return; // mantém o ficheiro antigo intacto
        }
        if (file.exists() && !file.delete()) {
            tmp.delete();
            return;
        }
        if (!tmp.renameTo(file)) {
            tmp.delete();
        }
    }
}
