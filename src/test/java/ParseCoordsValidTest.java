import spreadsheet.model.Coord;
import spreadsheet.sexp.Parser;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests valid coordinate parsing cases.
 */
public final class ParseCoordsValidTest {

  @Test
  public void testSingleCell() {
    assertEquals(List.of(new Coord(1, 1)), Parser.parseCoords("A1"));
    assertEquals(List.of(new Coord(4, 28)), Parser.parseCoords("d28"));
    assertEquals(List.of(new Coord(26 * 2 + 20, 7)), Parser.parseCoords("BT7"));
    assertEquals(List.of(new Coord((26 * 26) * 11 + 26 * 5 + 23, 7926)),
        Parser.parseCoords("kEw7926"));
  }

  @Test
  public void testSingleCellRangesSameCell() {
    assertEquals(List.of(new Coord(3, 2)), Parser.parseCoords("C2:C2"));
  }

  @Test
  public void testHorizontalRange() {
    List<Coord> expected = new ArrayList<>();
    for (int i = 6; i <= 15; i++) {
      expected.add(new Coord(i, 5));
    }

    assertEquals(expected, Parser.parseCoords("F5:O5"));
  }

  @Test
  public void testVerticalRange() {
    List<Coord> expected = new ArrayList<>();
    for (int i = 2; i <= 35; i++) {
      expected.add(new Coord(10, i));
    }

    assertEquals(expected, Parser.parseCoords("J2:J35"));
  }

  @Test
  public void testRectangleRange() {
    List<Coord> expected = new ArrayList<>();

    for (int col = 21; col <= 28; col++) {
      for (int row = 8; row <= 13; row++) {
        expected.add(new Coord(col, row));
      }
    }

    assertEquals(expected, Parser.parseCoords("U8:AB13"));
  }
}