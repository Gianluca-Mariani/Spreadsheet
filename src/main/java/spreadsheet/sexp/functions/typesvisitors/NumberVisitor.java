package spreadsheet.sexp.functions.typesvisitors;

import spreadsheet.model.Worksheet;
import spreadsheet.sexp.SexpVisitor;
import spreadsheet.sexp.functions.BaseSexpVisitor;

/**
 * Extracts the numeric value from an {@link spreadsheet.sexp.SNumber}.
 */
public final class NumberVisitor extends BaseSexpVisitor<Double> implements SexpVisitor<Double> {

  public NumberVisitor(Worksheet worksheet) {
    super(worksheet);
  }

  @Override
  public Double visitNumber(double d) {
    return d;
  }
}
