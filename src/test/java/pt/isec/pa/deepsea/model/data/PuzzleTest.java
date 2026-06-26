package pt.isec.pa.deepsea.model.data;

import org.junit.jupiter.api.Test;

import java.io.Serializable;

import static org.junit.jupiter.api.Assertions.*;

public class PuzzleTest  {
    @Test
    void testPuzzleStartsSolved(){
        Puzzle p=new Puzzle();
        assertTrue(p.isSolved(), "O puzzle devia começar resolvido!");
    }

    @Test
    void testSlideDecreasesMoves(){
        Puzzle p = new Puzzle();
        int initialMoves = p.getMovesLeft();

        p.slide(Direction.UP);
        assertTrue(p.getMovesLeft()< initialMoves,"Os movimentos devem diminuir após um slide.");
    }
}
