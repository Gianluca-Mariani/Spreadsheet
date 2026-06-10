package spreadsheet.sexp;

import java.util.Objects;

/**
 * A string constant {@link Sexp}.
 */
public final class SString implements Sexp {
  private final String value;

  public SString(String value) {
    this.value = Objects.requireNonNull(value);
  }

  @Override
  public <R> R accept(SexpVisitor<R> visitor) {
    return visitor.visitString(this.value);
  }

  @Override
  public String toString() {
    return "\"" + this.value.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    SString sString = (SString) o;
    return value.equals(sString.value);
  }

  @Override
  public int hashCode() {
    return value.hashCode();
  }
}
