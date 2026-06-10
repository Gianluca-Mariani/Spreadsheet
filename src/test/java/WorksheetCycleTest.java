import spreadsheet.model.WorksheetImpl;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests detection of cyclic dependencies between cells.
 */
public final class WorksheetCycleTest {

  @Test
  public void testSelfReference() {
    WorksheetImpl worksheet = new WorksheetImpl(100, 100);

    assertThrows(IllegalStateException.class,
        () -> worksheet.setCell(5, 12, "=E12"));
  }

  @Test
  public void testTwoNodeCycle() {
    WorksheetImpl worksheet = new WorksheetImpl(100, 100);

    worksheet.setCell(5, 12, "=E13");

    assertThrows(IllegalStateException.class,
        () -> worksheet.setCell(5, 13, "=E12"));
  }

  @Test
  public void testComplexCycle() {
    WorksheetImpl worksheet = new WorksheetImpl(100, 100);

    assertThrows(IllegalStateException.class, () -> {
      worksheet.setCell(5, 3, "=E11");
      worksheet.setCell(5, 4, "=E3");
      worksheet.setCell(5, 11, "=(SUM E1:E10)");
    });
  }
}