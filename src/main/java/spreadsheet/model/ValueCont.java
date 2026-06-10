package spreadsheet.model;

import spreadsheet.sexp.Sexp;
import java.util.List;

/**
 * A cell containing a literal value.
 */
public final class ValueCont implements CellContent {

  private final Sexp value;

  /**
   * Creates a cell containing a literal value.
   *
   * @param value the stored value
   */
  ValueCont(final Sexp value) {
    this.value = value;
  }

  @Override
  public Sexp evaluateContent() {
    return this.value;
  }

  @Override
  public List<Coord> getReferences() {
    return List.of();
  }

  @Override
  public String toString() {
    return this.value.toString();
  }

  @Override
  public boolean equals(Object o) {
    if (o == this) {
      return true;
    }
    if (!(o instanceof ValueCont)) {
      return false;
    }

    ValueCont other = (ValueCont) o;
    return this.value.equals(other.value);
  }

  @Override
  public int hashCode() {
    return this.value.hashCode();
  }
}
