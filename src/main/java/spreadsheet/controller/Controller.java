package spreadsheet.controller;

/**
 * Controller for coordinating interactions between the view and the worksheet model.
 */
public interface Controller {

  /**
   * Updates a cell in the worksheet and refreshes any affected values in the view.
   *
   * @param col column index (1-based)
   * @param row row index (1-based)
   * @param contents new cell contents
   */
  void updateModel(int col, int row, String contents);

  /**
   * Saves the current worksheet to a file.
   *
   * @param filename output file path
   */
  void saveModel(String filename);
}
