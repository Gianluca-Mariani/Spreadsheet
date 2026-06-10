package spreadsheet.controller;

import spreadsheet.model.Coord;
import spreadsheet.model.Worksheet;
import spreadsheet.sexp.Sexp;
import spreadsheet.view.TextualView;
import spreadsheet.view.View;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Controller implementation.
 */
public final class ControllerImpl implements Controller {

  private final Worksheet model;
  private final View view;
  private final int noRows;
  private final int noCols;

  /**
   * Constructs a controller connecting the given model and view.
   *
   * @param model  worksheet model
   * @param view   worksheet view
   * @param noRows number of rows in the worksheet
   * @param noCols number of columns in the worksheet
   */
  public ControllerImpl(Worksheet model, View view, int noRows, int noCols) {
    this.model = model;
    this.view = view;
    this.view.linkController(this);
    this.noRows = noRows;
    this.noCols = noCols;
  }

  @Override
  public void updateModel(int col, int row, String contents) throws IllegalStateException {
    this.model.setCell(col + 1, row + 1, contents);
    this.updateAllCells();
  }

  @Override
  public void saveModel(String filename) {
    File file = new File(filename);
    try (PrintWriter writer = new PrintWriter(file)) {
      TextualView textView = new TextualView(writer, this.model);
      textView.writeFile();
    } catch (IOException e) {
      System.err.println("Invalid output file: " + e.getMessage());
    }
  }

  /**
   * Refreshes the view using the current worksheet state.
   */
  private void updateAllCells() {
    for (int i = 0; i < noRows; i++) {
      for (int j = 0; j < noCols; j++) {
        Sexp result = this.model.getEvaluatedCell(new Coord(j + 1, i + 1));
        if (result != null) {
          this.view.setCell(j + 1, i + 1, result.toString());
        } else {
          this.view.setCell(j + 1, i + 1, "");
        }
      }
    }
  }
}
