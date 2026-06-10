import spreadsheet.model.Coord;
import spreadsheet.model.WorksheetImpl;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests handling of invalid inputs such as malformed expressions.
 */
public final class WorksheetInvalidInputTest {

  @Test
  public void testInvalidCoordinates() {
    WorksheetImpl worksheet = new WorksheetImpl(100, 100);

    assertThrows(IllegalArgumentException.class,
        () -> worksheet.setCell(-2, 12, "false"));

    assertThrows(IllegalArgumentException.class,
        () -> worksheet.setCell(5, 0, "50"));

    assertThrows(IllegalArgumentException.class,
        () -> worksheet.setCell(145, 48, "23"));
  }

  @Test
  public void testInvalidSyntax() {
    WorksheetImpl worksheet = new WorksheetImpl(100, 100);

    assertThrows(IllegalArgumentException.class,
        () -> worksheet.setCell(5, 12, "A2"));

    assertThrows(IllegalArgumentException.class,
        () -> worksheet.setCell(5, 12, "=AAA102"));
  }

  @Test
  public void testInvalidMultiCellReference() {
    WorksheetImpl worksheet = new WorksheetImpl(100, 100);

    worksheet.setCell(5, 12, "=A2:B18");

    assertThrows(IllegalStateException.class,
        () -> worksheet.getEvaluatedCell(new Coord(5, 12)));
  }

  @Test
  public void testComparisonInvalidArgumentCount() {
    WorksheetImpl worksheet = new WorksheetImpl(100, 100);
    worksheet.setCell(1, 1, "14");

    assertThrows(IllegalStateException.class,
        () -> worksheet.setCell(1, 1, "=(< A1)"));
  }

  @Test
  public void testLongerInvalidArgumentCount() {
    WorksheetImpl worksheet = new WorksheetImpl(100, 100);
    worksheet.setCell(1, 1, "\"String\"");

    assertThrows(IllegalStateException.class,
        () -> worksheet.setCell(1, 1, "=(LONGER A1)"));
  }
}