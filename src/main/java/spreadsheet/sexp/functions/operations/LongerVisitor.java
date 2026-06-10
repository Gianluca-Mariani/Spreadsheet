package spreadsheet.sexp.functions.operations;

import spreadsheet.model.Worksheet;
import spreadsheet.sexp.SBoolean;
import spreadsheet.sexp.Sexp;
import spreadsheet.sexp.SexpVisitor;
import spreadsheet.sexp.functions.BaseSexpVisitor;
import java.util.List;

/**
 * Evaluates two string arguments and returns whether the first is longer than the second.
 */
public final class LongerVisitor extends BaseSexpVisitor<Sexp> implements SexpVisitor<Sexp> {


  public LongerVisitor(Worksheet worksheet) {
    super(worksheet);
  }

  @Override
  public Sexp visitSList(List<Sexp> l) throws IllegalArgumentException {

    // Check that there are two input arguments
    if (l.size() != 2) {
      throw new IllegalArgumentException("two arguments needed for operation");
    }

    // Evaluate the inputs to Sexp
    String left = evaluateString(l.get(0));
    String right = evaluateString(l.get(1));

    return new SBoolean(left.length() > right.length());
  }
}
