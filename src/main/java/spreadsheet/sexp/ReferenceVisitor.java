package spreadsheet.sexp;

import spreadsheet.model.Coord;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Visitor that collects all cell references contained in an {@link Sexp}.
 */
public final class ReferenceVisitor implements SexpVisitor<List<Coord>> {

  @Override
  public List<Coord> visitBoolean(boolean b) {
    return List.of();
  }

  @Override
  public List<Coord> visitNumber(double d) {
    return List.of();
  }

  @Override
  public List<Coord> visitSList(List<Sexp> l) {
    List<Coord> references = new ArrayList<>();

    // Get all references of list elements
    for (Sexp sexp : l) {
      references.addAll(sexp.accept(this));
    }
    return references;
  }

  @Override
  public List<Coord> visitSymbol(String s) {
    // Returns empty list if parser does not find a match to reference pattern
    return Objects.requireNonNullElseGet(Parser.parseCoords(s), ArrayList::new);
  }

  @Override
  public List<Coord> visitString(String s) {
    return List.of();
  }
}
