import spreadsheet.sexp.Parser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests invalid coordinate parsing cases.
 */
public final class ParseCoordsInvalidTest {

  @Test
  public void testInvalidFormatsReturnNull() {
    assertNull(Parser.parseCoords("$sc"));
    assertNull(Parser.parseCoords("A2d"));
    assertNull(Parser.parseCoords("D12:"));
    assertNull(Parser.parseCoords("ES23:21"));
    assertNull(Parser.parseCoords("T245:AF31R"));
    assertNull(Parser.parseCoords("A-2"));
    assertNull(Parser.parseCoords("D-5:F0"));
  }

  @Test
  public void testInvalidRangeOrderThrows() {
    assertThrows(IllegalArgumentException.class, () ->
        Parser.parseCoords("C23:D21"));

    assertThrows(IllegalArgumentException.class, () ->
        Parser.parseCoords("F12:D38"));

    assertThrows(IllegalArgumentException.class, () ->
        Parser.parseCoords("G25:A3"));
  }
}