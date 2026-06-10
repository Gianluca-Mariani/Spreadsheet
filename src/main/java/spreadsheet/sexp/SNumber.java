package spreadsheet.sexp;

/**
 * A numeric constant {@link Sexp}.
 */
public final class SNumber implements Sexp {
  private final double value;

  public SNumber(double value) {
    this.value = value;
  }

  @Override
  public <R> R accept(SexpVisitor<R> visitor) {
    return visitor.visitNumber(this.value);
  }

  @Override
  public String toString() {
    return Double.toString(this.value);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    SNumber sNumber = (SNumber) o;
    return Double.compare(sNumber.value, value) == 0;
  }

  @Override
  public int hashCode() {
    return Double.hashCode(value);
  }
}
