import spreadsheet.model.Coord;
import spreadsheet.model.WorksheetImpl;
import spreadsheet.sexp.SBoolean;
import spreadsheet.sexp.SNumber;
import spreadsheet.sexp.SString;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * Tests evaluation of literal cell values, including numbers, booleans, and strings.
 */
public final class WorksheetValuesTest {

  @Test
  public void testEmptyAndDelete() {
    WorksheetImpl worksheet = new WorksheetImpl(100, 100);

    assertEquals("", worksheet.getStringCell(new Coord(1, 1)));
    assertNull(worksheet.getEvaluatedCell(new Coord(1, 1)));

    worksheet.setCell(1, 81, "false");
    assertEquals("A81 false", worksheet.getStringCell(new Coord(1, 81)));

    worksheet.deleteCell(new Coord(1, 81));
    assertEquals("", worksheet.getStringCell(new Coord(1, 81)));
    assertNull(worksheet.getEvaluatedCell(new Coord(1, 81)));
  }

  @Test
  public void testPrimitiveTypes() {
    WorksheetImpl worksheet = new WorksheetImpl(100, 100);

    worksheet.setCell(4, 8, "true");
    assertEquals(new SBoolean(true), worksheet.getEvaluatedCell(new Coord(4, 8)));

    worksheet.setCell(2, 5, "58");
    assertEquals(new SNumber(58.0), worksheet.getEvaluatedCell(new Coord(2, 5)));

    worksheet.setCell(7, 15,
        "\"This is a string with one backslash \\\\, say \\\"Hi!\\\"\"");

    assertEquals(
        new SString("This is a string with one backslash \\, say \"Hi!\""),
        worksheet.getEvaluatedCell(new Coord(7, 15))
    );
  }
}