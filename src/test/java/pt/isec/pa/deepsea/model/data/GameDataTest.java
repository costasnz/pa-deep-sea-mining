package pt.isec.pa.deepsea.model.data;

import org.junit.jupiter.api.Test;

import java.io.Serializable;

import static org.junit.jupiter.api.Assertions.*;

public class GameDataTest implements Serializable {

    @Test
    void testInitGameCreatesObjects() {
        GameData gd = new GameData();
        // initGame() é chamado no construtor, por isso os objetos não podem ser null

        assertNotNull(gd.getShip(), "O Navio deve ser criado no initGame");
        assertNotNull(gd.getSurfaceGrid(), "A Grelha deve ser criada no initGame");
        assertNotNull(gd.getPuzzle(), "O Puzzle deve ser criado no initGame");
    }

    @Test
    void testInitialState() {
        GameData gd = new GameData();
        // Verifica se o puzzle dentro do GameData começa com os movimentos certos
        assertEquals(IGameConstants.PUZZLE_MAX_MOVES, gd.getPuzzle().getMovesLeft());
    }
}
