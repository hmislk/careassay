package lk.carecode.careassay.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import javax.persistence.*;

/** Permanent record. It has no setters, and an update or a delete through JPA fails. */
@Entity
@Table(name = "result_change")
public class ResultChange implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private TestOrder testOrder;
    @Column(precision = 24, scale = 10)
    private BigDecimal oldValue;
    @Column(precision = 24, scale = 10)
    private BigDecimal newValue;
    @Column(nullable = false)
    private boolean oldBelowDetection;
    @Column(nullable = false)
    private boolean newBelowDetection;
    @ManyToOne(optional = false)
    private LabUser changedBy;
    @Column(nullable = false)
    private LocalDateTime changedAt;
    @Column(nullable = false, length = 500)
    private String reason;

    protected ResultChange() { }

    public ResultChange(TestOrder testOrder, BigDecimal oldValue, BigDecimal newValue, boolean oldBelowDetection, boolean newBelowDetection, LabUser changedBy, LocalDateTime changedAt, String reason) {
        this.testOrder = testOrder;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.oldBelowDetection = oldBelowDetection;
        this.newBelowDetection = newBelowDetection;
        this.changedBy = changedBy;
        this.changedAt = changedAt;
        this.reason = reason;
    }

    @PreUpdate
    @PreRemove
    void refuseChange() { throw new IllegalStateException("ResultChange is a permanent record"); }

    public Long getId() { return id; }
    public TestOrder getTestOrder() { return testOrder; }
    public BigDecimal getOldValue() { return oldValue; }
    public BigDecimal getNewValue() { return newValue; }
    public boolean isOldBelowDetection() { return oldBelowDetection; }
    public boolean isNewBelowDetection() { return newBelowDetection; }
    public LabUser getChangedBy() { return changedBy; }
    public LocalDateTime getChangedAt() { return changedAt; }
    public String getReason() { return reason; }
}
