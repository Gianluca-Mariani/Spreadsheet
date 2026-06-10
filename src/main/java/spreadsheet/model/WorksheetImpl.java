package spreadsheet.model;

import java.util.ArrayDeque;
import java.util.Deque;
import spreadsheet.sexp.Parser;
import spreadsheet.sexp.Sexp;
import spreadsheet.sexp.CellValueTypeVisitor;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Worksheet implementation backed by a 2D grid of cells. Supports values, formulas, and
 * dependency-based evaluation.
 */
public final class WorksheetImpl implements Worksheet {

  private final int noRows;
  private final int noCols;
  private final List<List<CellContent>> cells = new ArrayList<>();

  public WorksheetImpl(int noRows, int noCols) {
    this.noRows = noRows;
    this.noCols = noCols;
    this.initializeBlank();
  }

  @Override
  public String getStringCell(Coord coord) throws IllegalArgumentException {
    int row = coord.getRow() - 1;  // Converted to 0-based index
    int col = coord.getCol() - 1;
    this.checkBounds(row, col, coord);
    if (this.cells.get(row).get(col) == null) {
      return "";
    }
    String cellName = coord.toString();
    return cellName + " " + this.cells.get(row).get(col).toString();
  }

  @Override
  public Sexp getEvaluatedCell(Coord coord)
      throws IllegalArgumentException, IllegalStateException {
    int row = coord.getRow() - 1;
    int col = coord.getCol() - 1;
    this.checkBounds(row, col, coord);
    if (this.cells.get(row).get(col) == null) {
      return null;
    }

    Sexp sexp;
    try {
      sexp = this.cells.get(row).get(col).evaluateContent();
    } catch (IllegalStateException | IllegalArgumentException | UnsupportedOperationException e) {
      throw new IllegalStateException("Error in cell " + coord, e);
    }

    if (sexp == null) {
      return null;
    }
    if (sexp.accept(new CellValueTypeVisitor())) {
      return sexp;
    } else {
      throw new IllegalStateException(
          "Error in cell " + coord + ": evaluated value is not a valid Sexp type");
    }
  }

  @Override
  public void setCell(int col, int row, String contents)
      throws IllegalArgumentException, IllegalStateException {
    row = row - 1;
    col = col - 1;
    if (row < 0 || row >= noRows || col < 0 || col >= noCols) {
      throw new IllegalArgumentException(
          "Invalid cell coordinates: " + new Coord(col + 1, row + 1));
    }
    if (contents.isEmpty()) {
      this.cells.get(row).set(col, null);
      return;
    }
    if (contents.charAt(0) == '=') {
      String expr = contents.substring(1);
      Sexp sexp = Parser.parse(expr);
      CellContent old = this.cells.get(row).get(col);
      this.cells.get(row).set(col, new SexpCont(sexp, this));

      if (this.isCyclic(col, row)) {
        this.cells.get(row).set(col, old);
        throw new IllegalStateException(
            "Error in cell " + new Coord(col + 1, row + 1) + ": cyclic references not allowed");
      }

    } else {
      Sexp sexp = Parser.parse(contents);
      if (sexp.accept(new CellValueTypeVisitor())) {
        this.cells.get(row).set(col, new ValueCont(sexp));
      } else {
        throw new IllegalArgumentException(
            "Error in cell " + new Coord(col + 1, row + 1)
                + ": Invalid value type for cell content");
      }
    }
  }

  @Override
  public void deleteCell(Coord coord) throws IllegalArgumentException {
    int row = coord.getRow() - 1;
    int col = coord.getCol() - 1;
    this.checkBounds(row, col, coord);
    this.cells.get(row).set(col, null);
  }

  /**
   * Initializes all cells as empty.
   */
  private void initializeBlank() {
    for (int i = 0; i < noRows; i++) {
      List<CellContent> col = new ArrayList<>(noCols);
      for (int j = 0; j < noCols; j++) {
        col.add(null);
      }
      this.cells.add(col);
    }
  }

  /**
   * Checks whether coordinates are within worksheet bounds.
   */
  private void checkBounds(int row, int col, Coord original) {
    if (row < 0 || row >= noRows || col < 0 || col >= noCols) {
      throw new IllegalArgumentException("Invalid cell coordinates: " + original);
    }
  }

  /**
   * Detects whether inserting the current cell creates a cycle in the dependency graph.
   */
  private boolean isCyclic(int col, int row) throws IllegalArgumentException {
    Deque<Coord> toVisit = new ArrayDeque<>(this.cells.get(row).get(col).getReferences());
    while (!toVisit.isEmpty()) {
      Coord curr = toVisit.removeFirst();
      int rowCurr = curr.getRow() - 1;
      int colCurr = curr.getCol() - 1;

      // cycle detected
      if (rowCurr == row && colCurr == col) {
        return true;
      }

      if (rowCurr < 0 || rowCurr >= noRows || colCurr < 0 || colCurr >= noCols) {
        throw new IllegalArgumentException(
            "Invalid cell coordinates: " + new Coord(colCurr + 1, rowCurr + 1));
      }

      CellContent next = this.cells.get(rowCurr).get(colCurr);
      if (next != null) {
        toVisit.addAll(next.getReferences());
      }
    }
    return false;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    } else {
      WorksheetImpl worksheet = (WorksheetImpl) o;
      return this.noRows == worksheet.noRows && this.noCols == worksheet.noCols
          && this.cells.equals(worksheet.cells);
    }
  }

  @Override
  public int hashCode() {
    return Objects.hash(this.noRows, this.noCols, this.cells);
  }

  @Override
  public String toString() {
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < noRows; i++) {
      for (int j = 0; j < noCols; j++) {
        if (this.cells.get(i).get(j) != null) {
          String current = this.getStringCell(new Coord(j + 1, i + 1));
          if (!current.isEmpty()) {
            sb.append(current);
            sb.append("\n");
          }
        }
      }
    }
    return sb.toString();
  }
}