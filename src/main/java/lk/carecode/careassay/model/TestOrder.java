package lk.carecode.careassay.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import javax.persistence.*;

@Entity
@Table(name = "test_order",
        uniqueConstraints = @UniqueConstraint(columnNames = {"sample_id", "method_id"}))
public class TestOrder implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private LabSample sample;
    @ManyToOne(optional = false)
    private TestMethod method;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ResultStatus status = ResultStatus.ORDERED;
    @Column(precision = 24, scale = 10)
    private BigDecimal resultValue;
    @Column(nullable = false)
    private boolean belowDetection;
    private Boolean outsideLimit;
    @Column(precision = 24, scale = 10)
    private BigDecimal appliedMinimum;
    @Column(precision = 24, scale = 10)
    private BigDecimal appliedMaximum;
    @ManyToOne
    private LabUser enteredBy;
    private LocalDateTime enteredAt;
    @ManyToOne
    private LabUser reviewedBy;
    private LocalDateTime reviewedAt;
    @ManyToOne
    private LabUser approvedBy;
    private LocalDateTime approvedAt;

    public Long getId() { return id; }

    public LabSample getSample() { return sample; }
    public void setSample(LabSample sample) { this.sample = sample; }

    public TestMethod getMethod() { return method; }
    public void setMethod(TestMethod method) { this.method = method; }

    public ResultStatus getStatus() { return status; }
    public void setStatus(ResultStatus status) { this.status = status; }

    public BigDecimal getResultValue() { return resultValue; }
    public void setResultValue(BigDecimal resultValue) { this.resultValue = resultValue; }

    public boolean isBelowDetection() { return belowDetection; }
    public void setBelowDetection(boolean belowDetection) { this.belowDetection = belowDetection; }

    public Boolean getOutsideLimit() { return outsideLimit; }
    public void setOutsideLimit(Boolean outsideLimit) { this.outsideLimit = outsideLimit; }

    public BigDecimal getAppliedMinimum() { return appliedMinimum; }
    public void setAppliedMinimum(BigDecimal appliedMinimum) { this.appliedMinimum = appliedMinimum; }

    public BigDecimal getAppliedMaximum() { return appliedMaximum; }
    public void setAppliedMaximum(BigDecimal appliedMaximum) { this.appliedMaximum = appliedMaximum; }

    public LabUser getEnteredBy() { return enteredBy; }
    public void setEnteredBy(LabUser enteredBy) { this.enteredBy = enteredBy; }

    public LocalDateTime getEnteredAt() { return enteredAt; }
    public void setEnteredAt(LocalDateTime enteredAt) { this.enteredAt = enteredAt; }

    public LabUser getReviewedBy() { return reviewedBy; }
    public void setReviewedBy(LabUser reviewedBy) { this.reviewedBy = reviewedBy; }

    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }

    public LabUser getApprovedBy() { return approvedBy; }
    public void setApprovedBy(LabUser approvedBy) { this.approvedBy = approvedBy; }

    public LocalDateTime getApprovedAt() { return approvedAt; }
    public void setApprovedAt(LocalDateTime approvedAt) { this.approvedAt = approvedAt; }

    @Override
    public boolean equals(Object o) { return this == o || (o instanceof TestOrder && id != null && id.equals(((TestOrder) o).id)); }

    @Override
    public int hashCode() { return TestOrder.class.hashCode(); }
}
