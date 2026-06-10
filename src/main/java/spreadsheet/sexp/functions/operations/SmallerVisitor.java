package spreadsheet.sexp.functions.operations;

import spreadsheet.model.Worksheet;
import spreadsheet.sexp.SBoolean;
import spreadsheet.sexp.Sexp;
import spreadsheet.sexp.SexpVisitor;
import spreadsheet.sexp.functions.BaseSexpVisitor;
import java.util.List;

/**
 * Evaluates two number arguments and returns whether the first is smaller than the second.
 */
public final class SmallerVisitor extends BaseSexpVisitor<Sexp> implements SexpVisitor<Sexp> {

  public SmallerVisitor(Worksheet worksheet) {
    super(worksheet);
  }

  @Override
  public Sexp visitSList(List<Sexp> l)
      throws IllegalArgumentException, IllegalStateException {

    // Check that there are two input arguments
    if (l.size() != 2) {
      throw new IllegalArgumentException("two arguments needed for operation");
    }

    // Evaluate the inputs to Sexp
    double left = evaluateNumber(l.get(0));
    double right = evaluateNumber(l.get(1));

    return new SBoolean(left < right);
  }
}
