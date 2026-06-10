package spreadsheet.sexp.functions;

import spreadsheet.model.Coord;
import spreadsheet.model.Worksheet;
import spreadsheet.sexp.Parser;
import spreadsheet.sexp.SBoolean;
import spreadsheet.sexp.SList;
import spreadsheet.sexp.SNumber;
import spreadsheet.sexp.SString;
import spreadsheet.sexp.Sexp;
import spreadsheet.sexp.SexpVisitor;
import spreadsheet.sexp.functions.operations.LongerVisitor;
import spreadsheet.sexp.functions.operations.SmallerVisitor;
import spreadsheet.sexp.functions.typesvisitors.SymbolVisitor;
import spreadsheet.sexp.functions.wrappers.WrapperProductVisitor;
import spreadsheet.sexp.functions.wrappers.WrapperSumVisitor;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * First processor of all Sexp, sends to further visitors if necessary.
 */
public final class InputVisitor extends BaseSexpVisitor<Sexp> implements SexpVisitor<Sexp> {

  private final SymbolVisitor symbolVisitor;
  private final Map<String, SexpVisitor<Sexp>> knownCommands;

  public InputVisitor(Worksheet worksheet) {
    super(worksheet);
    this.symbolVisitor = new SymbolVisitor(worksheet);

    this.knownCommands = new HashMap<>();
    this.knownCommands.put("SUM", new WrapperSumVisitor(worksheet));
    this.knownCommands.put("PRODUCT", new WrapperProductVisitor(worksheet));
    this.knownCommands.put("<", new SmallerVisitor(worksheet));
    this.knownCommands.put("LONGER", new LongerVisitor(worksheet));
  }

  @Override
  public Sexp visitBoolean(boolean b) {
    return new SBoolean(b);
  }

  @Override
  public Sexp visitNumber(double d) {
    return new SNumber(d);
  }

  @Override
  public Sexp visitSList(List<Sexp> l) throws IllegalArgumentException {
    // Lists allow performing operations. First argument is operation name, rest parameters
    if (l.isEmpty()) {
      throw new IllegalArgumentException("empty operation list");
    }

    // First element must be a symbol, determines the operation, rest is operation arguments
    String op = l.get(0).accept(symbolVisitor);
    SList args = new SList(l.subList(1, l.size()));

    // Null visitor from HashMap if operation not implemented, throws exception
    SexpVisitor<Sexp> v = knownCommands.get(op);
    if (v == null) {
      throw new IllegalArgumentException("unsupported operation: " + op);
    } else {
      return args.accept(v);
    }
  }

  @Override
  public Sexp visitSymbol(String s) {
    // Single symbol must be cell reference (single or multiple)
    List<Coord> coords = Parser.parseCoords(s);
    List<Sexp> values = resolveCoords(coords);

    // For single references, return the only Sexp in rsf, not the rsf Slit
    // Important for operations that take a fixed number of arguments (e.g.: <, LONGER)
    if (values.size() == 1) {
      return values.get(0);
    } else {
      return new SList(values);
    }
  }

  @Override
  public Sexp visitString(String s) {
    return new SString(s);
  }

  /**
   * Resolves a list of cell coordinates to their evaluated values.
   *
   * @param coords coordinates to evaluate
   * @return evaluated values of the referenced cells
   * @throws IllegalArgumentException if the coordinates are null
   */
  private List<Sexp> resolveCoords(List<Coord> coords) throws IllegalArgumentException {
    List<Sexp> result = new ArrayList<>();

    // null if symbol matched no cell reference pattern -> invalid reference
    if (coords == null) {
      throw new IllegalArgumentException("invalid cell reference");
    }

    // Evaluate Sexp of all referenced cells
    for (Coord coord : coords) {
      result.add(getWorksheet().getEvaluatedCell(coord));
    }

    return result;
  }
}
