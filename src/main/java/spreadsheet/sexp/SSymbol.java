package spreadsheet.sexp;

import java.util.Objects;

/**
 * An arbitrary symbol.
 */
public final class SSymbol implements Sexp {
  private final String value;

  public SSymbol(String name) {
    this.value = Objects.requireNonNull(name);
  }

  @Override
  public <R> R accept(SexpVisitor<R> visitor) {
    return visitor.visitSymbol(this.value);
  }

  @Override
  public String toString() {
    return this.value;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    SSymbol sSymbol = (SSymbol) o;
    return value.equals(sSymbol.value);
  }

  @Override
  public int hashCode() {
    return value.hashCode();
  }
}
