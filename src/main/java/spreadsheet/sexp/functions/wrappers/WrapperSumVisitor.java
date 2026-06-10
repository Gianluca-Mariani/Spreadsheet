package spreadsheet.sexp.functions.wrappers;

import spreadsheet.model.Worksheet;
import spreadsheet.sexp.SList;
import spreadsheet.sexp.SNumber;
import spreadsheet.sexp.Sexp;
import spreadsheet.sexp.SexpVisitor;
import spreadsheet.sexp.functions.BaseSexpVisitor;
import spreadsheet.sexp.functions.operations.SumVisitor;
import java.util.List;

/**
 * Visitor that evaluates SUM arguments contained in an {@link SList}
 * and returns the result as an {@link SNumber}.
 */
public final class WrapperSumVisitor extends BaseSexpVisitor<Sexp> implements SexpVisitor<Sexp> {

  private final SumVisitor sumVisitor;

  public WrapperSumVisitor(Worksheet worksheet) {
    super(worksheet);
    this.sumVisitor = new SumVisitor(worksheet);
  }

  @Override
  public Sexp visitSList(List<Sexp> l) {
    return new SNumber((new SList(l).accept(sumVisitor)));
  }
}
