package spreadsheet.model;

import spreadsheet.sexp.Sexp;
import java.util.List;

/**
 * Represents the contents of a spreadsheet cell.
 *
 * <p>Implementations may represent either literal values or formulas.
 * Empty cells are represented by the absence of a CellContent instance.</p>
 */
public interface CellContent {

  /**
   * Evaluates this cell content and returns the resulting value.
   *
   * @return the evaluated S-expression value
   */
  Sexp evaluateContent();

  /**
   * Returns all cells directly referenced by this content.
   *
   * <p>Only direct references are included. References introduced
   * indirectly through other cells are not expanded.</p>
   *
   * @return a list of referenced cell coordinates
   */
  List<Coord> getReferences();
}
