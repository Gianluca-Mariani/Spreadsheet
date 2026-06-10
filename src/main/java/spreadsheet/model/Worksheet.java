package spreadsheet.model;

import spreadsheet.sexp.Sexp;

/**
 * Represents a spreadsheet worksheet and provides operations for querying, modifying, and
 * evaluating cell contents.
 */
public interface Worksheet {

  /**
   * Returns the raw contents of a cell as entered by the user.
   *
   * @param coord the cell coordinate
   * @return the cell contents in textual form
   */
  String getStringCell(Coord coord);

  /**
   * Evaluates and returns the value of the specified cell.
   *
   * @param coord the cell coordinate
   * @return the evaluated cell value, or null if the cell is empty
   */
  Sexp getEvaluatedCell(Coord coord);

  /**
   * Sets the given cell to the given content. The proper type of cell is created based on the
   * contents of the input string
   *
   * @param col      column of cell
   * @param row      row of cell
   * @param contents content to set the cell to
   */
  void setCell(int col, int row, String contents);

  /**
   * Deletes the content of the cell
   *
   * @param coord coordinate of the cell to empty
   */
  void deleteCell(Coord coord);

}
