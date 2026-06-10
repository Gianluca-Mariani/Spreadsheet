import spreadsheet.model.Coord;
import spreadsheet.model.WorksheetImpl;
import spreadsheet.sexp.SBoolean;
import spreadsheet.sexp.SNumber;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests evaluation of spreadsheet formulas including SUM, PRODUCT, < and LONGER operations.
 */
public final class WorksheetFormulaTest {

  @Test
  public void testSum() {
    WorksheetImpl worksheet = new WorksheetImpl(100, 100);

    worksheet.setCell(2, 5, "58");
    worksheet.setCell(12, 35, "=(SUM B5)");

    assertEquals(new SNumber(58.0),
        worksheet.getEvaluatedCell(new Coord(12, 35)));

    worksheet.setCell(1, 3, "=(SUM 2 5)");
    assertEquals(new SNumber(7.0),
        worksheet.getEvaluatedCell(new Coord(1, 3)));
  }

  @Test
  public void testSumRange() {
    WorksheetImpl worksheet = new WorksheetImpl(100, 100);

    worksheet.setCell(1, 1, "4");
    worksheet.setCell(1, 2, "7");
    worksheet.setCell(1, 3, "\"This is a string\"");
    worksheet.setCell(1, 4, "=(SUM A1:B3)");
    assertEquals(new SNumber(11.0),
        worksheet.getEvaluatedCell(new Coord(1, 4)));
  }

  @Test
  public void testSumEmptyRange() {
    WorksheetImpl worksheet = new WorksheetImpl(100, 100);

    worksheet.setCell(2, 1, "=(SUM A1:A5)");
    assertEquals(new SNumber(0.0),
        worksheet.getEvaluatedCell(new Coord(2, 1)));
  }

  @Test
  public void testProduct() {
    WorksheetImpl worksheet = new WorksheetImpl(100, 100);

    worksheet.setCell(22, 77, "=(PRODUCT 2 5)");
    assertEquals(new SNumber(10.0),
        worksheet.getEvaluatedCell(new Coord(22, 77)));
  }

  @Test
  public void testProductRange() {
    WorksheetImpl worksheet = new WorksheetImpl(100, 100);

    worksheet.setCell(1, 1, "3");
    worksheet.setCell(1, 2, "5");
    worksheet.setCell(1, 3, "\"This is a string\"");
    worksheet.setCell(1, 4, "=(PRODUCT A1:B3)");
    assertEquals(new SNumber(15.0),
        worksheet.getEvaluatedCell(new Coord(1, 4)));
  }

  @Test
  public void testProductEmptyRange() {
    WorksheetImpl worksheet = new WorksheetImpl(100, 100);

    worksheet.setCell(2, 1, "=(PRODUCT A1:A5)");
    assertEquals(new SNumber(0.0),
        worksheet.getEvaluatedCell(new Coord(2, 1)));
  }

  @Test
  public void testComparison() {
    WorksheetImpl worksheet = new WorksheetImpl(100, 100);

    worksheet.setCell(10, 4, "2");
    worksheet.setCell(10, 5, "5");
    worksheet.setCell(10, 6, "=(< J4 J5)");

    assertEquals(new SBoolean(true),
        worksheet.getEvaluatedCell(new Coord(10, 6)));
  }

  @Test
  public void testLonger() {
    WorksheetImpl worksheet = new WorksheetImpl(100, 100);

    worksheet.setCell(1, 1, "\"Short\"");
    worksheet.setCell(1, 2, "\"Much longer string\"");

    worksheet.setCell(1, 3, "=(LONGER A1 A2)");

    assertEquals(new SBoolean(false),
        worksheet.getEvaluatedCell(new Coord(1, 3)));
  }

  @Test
  public void testNestedExpressions() {
    WorksheetImpl worksheet = new WorksheetImpl(100, 100);

    worksheet.setCell(1, 1, "2");
    worksheet.setCell(1, 2, "5");
    worksheet.setCell(1, 3, "=A1");

    worksheet.setCell(2, 1, "3");
    worksheet.setCell(2, 2, "4");
    worksheet.setCell(2, 3, "=B2");

    worksheet.setCell(3, 1, "=(< (SUM A1:A3) (PRODUCT B1 B2 B3))");

    assertEquals(new SBoolean(true),
        worksheet.getEvaluatedCell(new Coord(3, 1)));
  }

}