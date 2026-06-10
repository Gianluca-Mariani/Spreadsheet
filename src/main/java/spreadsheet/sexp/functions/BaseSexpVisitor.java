package spreadsheet.sexp.functions;

import spreadsheet.model.Worksheet;
import spreadsheet.sexp.Sexp;
import spreadsheet.sexp.SexpVisitor;
import java.util.List;
import spreadsheet.sexp.functions.typesvisitors.NumberVisitor;
import spreadsheet.sexp.functions.typesvisitors.StringVisitor;

/**
 * Abstract class, throws UnsupportedOperationException on every input type. Override methods in
 * concrete function class extensions for supported types.
 */
public abstract class BaseSexpVisitor<R> implements SexpVisitor<R> {

  private final Worksheet worksheet;

  public BaseSexpVisitor(Worksheet worksheet) {
    this.worksheet = worksheet;
  }

  /**
   * Returns the worksheet associated with this visitor.
   *
   * @return the worksheet used for evaluating expressions
   */
  protected Worksheet getWorksheet() {
    return worksheet;
  }

  @Override
  public R visitBoolean(boolean b) throws UnsupportedOperationException {
    throw new UnsupportedOperationException("boolean type not allowed for operation");
  }

  @Override
  public R visitNumber(double d) throws UnsupportedOperationException {
    throw new UnsupportedOperationException("double type not allowed for operation");
  }

  @Override
  public R visitSList(List<Sexp> l) throws UnsupportedOperationException {
    throw new UnsupportedOperationException("list type not allowed for operation");
  }

  @Override
  public R visitSymbol(String s) throws UnsupportedOperationException {
    throw new UnsupportedOperationException("symbol type not allowed for operation");
  }

  @Override
  public R visitString(String s) throws UnsupportedOperationException {
    throw new UnsupportedOperationException("string type not allowed for operation");
  }

  /**
   * Evaluates an S-expression using the main {@link InputVisitor}. This resolves cell references,
   * operations, and nested expressions into a fully evaluated {@link Sexp}.
   *
   * @param sexp the expression to evaluate
   * @return the evaluated Sexp (never null if input is valid)
   * @throws IllegalStateException if evaluation produces null
   */
  protected Sexp evaluate(Sexp sexp) {
    Sexp evaluated = sexp.accept(new InputVisitor(getWorksheet()));

    if (evaluated == null) {
      throw new IllegalStateException("argument evaluated to null");
    }

    return evaluated;
  }

  /**
   * Evaluates an S-expression and extracts its string value.
   *
   * @param sexp expression expected to evaluate to a string
   * @return string content of the evaluated expression
   * @throws IllegalStateException if evaluation fails or result is not a string
   */
  protected String evaluateString(Sexp sexp) {
    return evaluate(sexp).accept(new StringVisitor(getWorksheet()));
  }

  /**
   * Evaluates an S-expression and extracts its numeric value.
   *
   * @param sexp expression expected to evaluate to a number
   * @return numeric value of the evaluated expression
   * @throws IllegalStateException if evaluation fails or result is not numeric
   */
  protected double evaluateNumber(Sexp sexp) {
    return evaluate(sexp).accept(new NumberVisitor(getWorksheet()));
  }
}
