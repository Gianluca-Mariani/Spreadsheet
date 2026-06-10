package spreadsheet.sexp.functions.wrappers;

import spreadsheet.model.Worksheet;
import spreadsheet.sexp.SList;
import spreadsheet.sexp.SNumber;
import spreadsheet.sexp.Sexp;
import spreadsheet.sexp.SexpVisitor;
import spreadsheet.sexp.functions.BaseSexpVisitor;
import spreadsheet.sexp.functions.operations.ProductVisitor;
import java.util.List;

/**
 * Visitor that evaluates PRODUCT arguments contained in an {@link SList}
 * and returns the result as an {@link SNumber}.
 */
public final class WrapperProductVisitor extends BaseSexpVisitor<Sexp> implements SexpVisitor<Sexp> {

  private final ProductVisitor productVisitor;

  public WrapperProductVisitor(Worksheet worksheet) {
    super(worksheet);
    this.productVisitor = new ProductVisitor(worksheet);
  }

  @Override
  public Sexp visitSList(List<Sexp> l) {
    return new SNumber(new SList(l).accept(productVisitor));
  }
}
