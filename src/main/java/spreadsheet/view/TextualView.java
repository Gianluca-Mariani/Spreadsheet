package spreadsheet.view;

import spreadsheet.controller.Controller;
import spreadsheet.model.Worksheet;
import java.io.PrintWriter;

/**
 * A textual representation of a worksheet that can be written to a file.
 */
public final class TextualView implements View {

  private final PrintWriter file;
  private final Worksheet worksheet;

  /**
   * Constructs a textual view for the given worksheet.
   *
   * @param file destination writer
   * @param worksheet worksheet to render
   */
  public TextualView(PrintWriter file, Worksheet worksheet) {
    this.file = file;
    this.worksheet = worksheet;
  }

  @Override
  public void setCell(int col, int row, String contents) {
    throw new UnsupportedOperationException("Cannot set cells for a TextualView");
  }

  @Override
  public void linkController(Controller controller) {
    throw new UnsupportedOperationException("No controller for a TextualView");
  }

  /**
   * Writes the worksheet contents to the configured writer.
   */
  public void writeFile() {
    file.write(worksheet.toString());
  }

}
