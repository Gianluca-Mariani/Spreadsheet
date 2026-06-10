package spreadsheet.sexp;

import java.util.List;

/**
 * Determines whether an S-expression is a valid atomic cell value.
 * Only literals (boolean, number, string) are allowed.
 */
public final class CellValueTypeVisitor implements SexpVisitor<Boolean> {

  @Override
  public Boolean visitBoolean(boolean b) {
    return true;
  }

  @Override
  public Boolean visitNumber(double d) {
    return true;
  }

  @Override
  public Boolean visitSList(List<Sexp> l) {
    return false;
  }

  @Override
  public Boolean visitSymbol(String s) {
    return false;
  }

  @Override
  public Boolean visitString(String s) {
    return true;
  }
}
