package spreadsheet.sexp.functions.typesvisitors;

import spreadsheet.model.Worksheet;
import spreadsheet.sexp.SexpVisitor;
import spreadsheet.sexp.functions.BaseSexpVisitor;

/**
 * Extracts the string value from an {@link spreadsheet.sexp.SString}.
 */
public final class StringVisitor extends BaseSexpVisitor<String> implements SexpVisitor<String> {

  public StringVisitor(Worksheet worksheet) {
    super(worksheet);
  }

  @Override
  public String visitString(String s) {
    return s;
  }
}
