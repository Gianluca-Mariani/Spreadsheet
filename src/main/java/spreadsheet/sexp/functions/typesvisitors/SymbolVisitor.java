package spreadsheet.sexp.functions.typesvisitors;

import spreadsheet.model.Worksheet;
import spreadsheet.sexp.SexpVisitor;
import spreadsheet.sexp.functions.BaseSexpVisitor;

/**
 * Extracts the symbol name from an {@link spreadsheet.sexp.SSymbol}.
 */
public final class SymbolVisitor extends BaseSexpVisitor<String> implements SexpVisitor<String> {

  public SymbolVisitor(Worksheet worksheet) {
    super(worksheet);
  }

  @Override
  public String visitSymbol(String s) {
    return s;
  }
}
