package lk.carecode.careassay.model;

import java.io.Serializable;
import java.math.BigDecimal;
import javax.persistence.*;

@Entity
@Table(name = "permitted_limit",
        uniqueConstraints = @UniqueConstraint(columnNames = {"method_id", "matrix"}))
public class PermittedLimit implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private TestMethod method;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Matrix matrix;
    @Column(precision = 24, scale = 10)
    private BigDecimal minimum;
    @Column(precision = 24, scale = 10)
    private BigDecimal maximum;
    private String source;

    public Long getId() { return id; }

    public TestMethod getMethod() { return method; }
    public void setMethod(TestMethod method) { this.method = method; }

    public Matrix getMatrix() { return matrix; }
    public void setMatrix(Matrix matrix) { this.matrix = matrix; }

    public BigDecimal getMinimum() { return minimum; }
    public void setMinimum(BigDecimal minimum) { this.minimum = minimum; }

    public BigDecimal getMaximum() { return maximum; }
    public void setMaximum(BigDecimal maximum) { this.maximum = maximum; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    @Override
    public boolean equals(Object o) { return this == o || (o instanceof PermittedLimit && id != null && id.equals(((PermittedLimit) o).id)); }

    @Override
    public int hashCode() { return PermittedLimit.class.hashCode(); }
}
