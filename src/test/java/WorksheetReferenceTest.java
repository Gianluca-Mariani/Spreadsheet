import spreadsheet.model.Coord;
import spreadsheet.model.WorksheetImpl;
import spreadsheet.sexp.SNumber;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Tests cell referencing functionality.
 */
public final class WorksheetReferenceTest {

  @Test
  public void testReferenceToEmptyCell() {
    WorksheetImpl worksheet = new WorksheetImpl(100, 100);

    worksheet.setCell(11, 35, "=B5");
    assertNull(worksheet.getEvaluatedCell(new Coord(11, 35)));
  }

  @Test
  public void testReferenceToValue() {
    WorksheetImpl worksheet = new WorksheetImpl(100, 100);

    worksheet.setCell(2, 5, "58");
    worksheet.setCell(11, 35, "=B5");

    assertEquals(new SNumber(58.0),
        worksheet.getEvaluatedCell(new Coord(11, 35)));
  }
}