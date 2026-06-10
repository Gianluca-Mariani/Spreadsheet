package spreadsheet.sexp.functions.operations;

import spreadsheet.model.Worksheet;
import spreadsheet.sexp.Sexp;
import spreadsheet.sexp.SexpVisitor;
import spreadsheet.sexp.functions.BaseSexpVisitor;
import spreadsheet.sexp.functions.InputVisitor;
import java.util.List;

/**
 * Returns the sum of all numeric arguments. Non-numeric arguments are ignored. If no numeric
 * arguments exist, returns 0.0.
 */
public final class SumVisitor extends BaseSexpVisitor<Double> implements SexpVisitor<Double> {

  public SumVisitor(Worksheet worksheet) {
    super(worksheet);
  }

  @Override
  public Double visitSList(List<Sexp> l) {

    double result = 0.0;
    InputVisitor evaluator = new InputVisitor(getWorksheet());

    for (Sexp sexp : l) {
      if (sexp == null) {
        continue;
      }

      try {
        Sexp evaluated = sexp.accept(evaluator);

        if (evaluated != null) {
          result += evaluated.accept(this);
        }

      } catch (UnsupportedOperationException e) {
        // ignore non-numeric values
      }
    }

    return result;
  }

  @Override
  public Double visitNumber(double d) {
    return d;
  }
}
