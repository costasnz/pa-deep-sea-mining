package pt.isec.pa.deepsea.model.state;

import org.junit.jupiter.api.Test;
import pt.isec.pa.deepsea.model.data.GameData;
import pt.isec.pa.deepsea.model.data.Direction;
import static org.junit.jupiter.api.Assertions.*;

class PuzzleStateTest {

    @Test
    void testPuzzleSlide() {
        GameData data = new GameData();
        DeepSeaContext context = new DeepSeaContext();
        PuzzleState state = new PuzzleState(context, data);

        // Testamos um movimento básico (UP)
        // Assume que Direction.UP existe no teu Enum Direction
        boolean result = state.slidePuzzle(Direction.UP);

        assertTrue(result, "O movimento de slide deve ser processado");
    }

    @Test
    void testPuzzleStateReportsCorrectState() {
        GameData data = new GameData();
        DeepSeaContext context = new DeepSeaContext();
        PuzzleState state = new PuzzleState(context, data);
        assertEquals(DeepSeaState.PUZZLE, state.getState(),
                "O PuzzleState deve reportar o estado PUZZLE");
    }
}