import spreadsheet.model.Worksheet;
import spreadsheet.model.WorksheetBuilderImpl;
import spreadsheet.model.WorksheetReader;
import spreadsheet.view.TextualView;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.Reader;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Tests the textual view via round-trip serialization: file → model → text → model → compare
 */
public final class TextualViewTest {

  private static final int NO_ROWS = 1000;
  private static final int NO_COLS = 1000;

  @Test
  public void testSimpleSpreadsheetRoundTrip() {
    Worksheet original = loadSheet("src/test/resources/examplesheets/simple-spdsht.txt");
    Worksheet roundTrip = roundTripThroughTextView(original);
    assertEquals(original, roundTrip, "Simple spreadsheet round-trip failed");
  }

  @Test
  public void testFormulaSpreadsheetRoundTrip() {
    Worksheet original = loadSheet("src/test/resources/examplesheets/formulas-spdsht.txt");
    Worksheet roundTrip = roundTripThroughTextView(original);
    assertEquals(original, roundTrip, "Formula spreadsheet round-trip failed");
  }

  /**
   * Reads a spreadsheet file into a Worksheet model.
   */
  private Worksheet loadSheet(String path) {
    try (Reader r = new FileReader(path)) {
      return WorksheetReader.read(new WorksheetBuilderImpl(NO_ROWS, NO_COLS), r);
    } catch (IOException e) {
      throw new IllegalStateException("Failed to read test file: " + path, e);
    }
  }

  /**
   * Writes a worksheet using TextualView, then reads it back into a new model.
   */
  private Worksheet roundTripThroughTextView(Worksheet sheet) {
    File tempFile;

    try {
      tempFile = File.createTempFile("spreadsheet-test-", ".txt");
      tempFile.deleteOnExit();

      try (PrintWriter writer = new PrintWriter(tempFile)) {
        TextualView view = new TextualView(writer, sheet);
        view.writeFile();
      }

      try (Reader r = new FileReader(tempFile)) {
        return WorksheetReader.read(new WorksheetBuilderImpl(NO_ROWS, NO_COLS), r);
      }

    } catch (IOException e) {
      throw new IllegalStateException("Round-trip test failed due to IO error", e);
    }
  }
}
