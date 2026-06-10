package spreadsheet.view;

import spreadsheet.controller.Controller;

/**
 * A view capable of displaying and updating worksheet data.
 */
public interface View {

  /**
   * Updates the displayed content of a cell.
   *
   * @param col      column index (1-based)
   * @param row      row index (1-based)
   * @param contents cell contents to display
   */
  void setCell(int col, int row, String contents);

  /**
   * Connects the view to its controller.
   *
   * @param controller controller handling user actions
   */
  void linkController(Controller controller);
}
