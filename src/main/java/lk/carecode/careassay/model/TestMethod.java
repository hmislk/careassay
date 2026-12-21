package lk.carecode.careassay.model;

import java.io.Serializable;
import java.math.BigDecimal;
import javax.persistence.*;

@Entity
@Table(name = "test_method")
public class TestMethod implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 40)
    private String code;
    @Column(nullable = false)
    private String name;
    private String methodReference;
    private String unit;
    @Column(precision = 24, scale = 10)
    private BigDecimal detectionLimit;
    @Column(nullable = false)
    private boolean active = true;

    public Long getId() { return id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getMethodReference() { return methodReference; }
    public void setMethodReference(String methodReference) { this.methodReference = methodReference; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public BigDecimal getDetectionLimit() { return detectionLimit; }
    public void setDetectionLimit(BigDecimal detectionLimit) { this.detectionLimit = detectionLimit; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    @Override
    public boolean equals(Object o) { return this == o || (o instanceof TestMethod && id != null && id.equals(((TestMethod) o).id)); }

    @Override
    public int hashCode() { return TestMethod.class.hashCode(); }
}
