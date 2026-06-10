package spreadsheet.sexp;

import java.util.Objects;

/**
 * A boolean constant {@link Sexp}.
 */
public final class SBoolean implements Sexp {
  private final boolean value;

  public SBoolean(boolean val) {
    this.value = val;
  }

  @Override
  public <R> R accept(SexpVisitor<R> visitor) {
    return visitor.visitBoolean(this.value);
  }

  @Override
  public String toString() {
    return Boolean.toString(this.value);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    SBoolean sBoolean = (SBoolean) o;
    return value == sBoolean.value;
  }

  @Override
  public int hashCode() {
    return Objects.hash(value);
  }
}
