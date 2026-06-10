package spreadsheet.sexp.functions.operations;

import spreadsheet.model.Worksheet;
import spreadsheet.sexp.Sexp;
import spreadsheet.sexp.SexpVisitor;
import spreadsheet.sexp.functions.BaseSexpVisitor;
import java.util.List;
import spreadsheet.sexp.functions.InputVisitor;

/**
 * Returns the product of all numeric arguments. Non-numeric arguments are ignored. If no numeric
 * arguments exist, returns 0.0.
 */
public final class ProductVisitor extends BaseSexpVisitor<Double>
    implements SexpVisitor<Double> {

  public ProductVisitor(Worksheet worksheet) {
    super(worksheet);
  }

  @Override
  public Double visitSList(List<Sexp> l) {

    double result = 1.0;
    boolean hasNumber = false;
    InputVisitor evaluator = new InputVisitor(getWorksheet());

    for (Sexp sexp : l) {
      if (sexp == null) {
        continue;
      }

      try {
        Sexp evaluated = sexp.accept(evaluator);

        if (evaluated != null) {
          result *= evaluated.accept(this);
          hasNumber = true;
        }

      } catch (UnsupportedOperationException e) {
        // ignore non-numeric values
      }
    }

    return hasNumber ? result : 0.0;
  }

  @Override
  public Double visitNumber(double d) {
    return d;
  }
}