package spreadsheet.model;

import spreadsheet.sexp.ReferenceVisitor;
import spreadsheet.sexp.Sexp;
import spreadsheet.sexp.functions.InputVisitor;
import java.util.ArrayList;
import java.util.List;

/**
 * A cell containing a formula represented as an S-expression.
 */
public final class SexpCont implements CellContent {

  private final Sexp sexp;
  private final Worksheet worksheet;
  private final List<Coord> references;

  SexpCont(Sexp sexp, Worksheet worksheet) {
    this.sexp = sexp;
    this.worksheet = worksheet;

    // Reference visitor to get all cells referenced by Sexp cell content
    this.references = this.sexp.accept(new ReferenceVisitor());
  }

  @Override
  public Sexp evaluateContent() {
    // Delegate evaluation to input visitor
    return this.sexp.accept(new InputVisitor(this.worksheet));
  }

  @Override
  public List<Coord> getReferences() {
    return new ArrayList<>(this.references);
  }

  @Override
  public String toString() {
    return "=" + this.sexp.toString();
  }

  @Override
  public boolean equals(Object o) {
    if (o == this) {
      return true;
    }
    if (!(o instanceof SexpCont)) {
      return false;
    }

    SexpCont other = (SexpCont) o;
    return this.sexp.equals(other.sexp);
  }

  @Override
  public int hashCode() {
    return this.sexp.hashCode();
  }
}
