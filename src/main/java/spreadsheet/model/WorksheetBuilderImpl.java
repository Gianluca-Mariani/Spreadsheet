package spreadsheet.model;

import spreadsheet.model.WorksheetReader.WorksheetBuilder;

/**
 * Builder used by WorksheetReader to construct a Worksheet from a file.
 */
public final class WorksheetBuilderImpl implements WorksheetBuilder<Worksheet> {

  /**
   * The worksheet being constructed.
   */
  private final Worksheet sheet;

  public WorksheetBuilderImpl(int noRows, int noCols) {
    this.sheet = new WorksheetImpl(noRows, noCols);
  }

  @Override
  public WorksheetBuilder<Worksheet> createCell(int col, int row, String contents) {
    this.sheet.setCell(col, row, contents);
    return this;
  }

  @Override
  public Worksheet createWorksheet() {
    return this.sheet;
  }
}
