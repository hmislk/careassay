package lk.carecode.careassay.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import javax.persistence.*;

@Entity
@Table(name = "lab_sample")
public class LabSample implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 40)
    private String sampleNumber;
    @ManyToOne(optional = false)
    private TestRequest request;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Matrix matrix;
    @Column(nullable = false)
    private String description;
    private String quantity;
    private String container;
    private String collectedPlace;
    private LocalDateTime collectedAt;
    private String collectedBy;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private SampleStatus status = SampleStatus.REGISTERED;
    private LocalDateTime receivedAt;
    @ManyToOne
    private LabUser receivedBy;
    private String conditionAtReceipt;
    @Column(precision = 6, scale = 2)
    private BigDecimal temperatureAtReceipt;
    @Column(length = 500)
    private String rejectionReason;
    @ManyToOne
    private StorageLocation location;

    public Long getId() { return id; }

    public String getSampleNumber() { return sampleNumber; }
    public void setSampleNumber(String sampleNumber) { this.sampleNumber = sampleNumber; }

    public TestRequest getRequest() { return request; }
    public void setRequest(TestRequest request) { this.request = request; }

    public Matrix getMatrix() { return matrix; }
    public void setMatrix(Matrix matrix) { this.matrix = matrix; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getQuantity() { return quantity; }
    public void setQuantity(String quantity) { this.quantity = quantity; }

    public String getContainer() { return container; }
    public void setContainer(String container) { this.container = container; }

    public String getCollectedPlace() { return collectedPlace; }
    public void setCollectedPlace(String collectedPlace) { this.collectedPlace = collectedPlace; }

    public LocalDateTime getCollectedAt() { return collectedAt; }
    public void setCollectedAt(LocalDateTime collectedAt) { this.collectedAt = collectedAt; }

    public String getCollectedBy() { return collectedBy; }
    public void setCollectedBy(String collectedBy) { this.collectedBy = collectedBy; }

    public SampleStatus getStatus() { return status; }
    public void setStatus(SampleStatus status) { this.status = status; }

    public LocalDateTime getReceivedAt() { return receivedAt; }
    public void setReceivedAt(LocalDateTime receivedAt) { this.receivedAt = receivedAt; }

    public LabUser getReceivedBy() { return receivedBy; }
    public void setReceivedBy(LabUser receivedBy) { this.receivedBy = receivedBy; }

    public String getConditionAtReceipt() { return conditionAtReceipt; }
    public void setConditionAtReceipt(String conditionAtReceipt) { this.conditionAtReceipt = conditionAtReceipt; }

    public BigDecimal getTemperatureAtReceipt() { return temperatureAtReceipt; }
    public void setTemperatureAtReceipt(BigDecimal temperatureAtReceipt) { this.temperatureAtReceipt = temperatureAtReceipt; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    public StorageLocation getLocation() { return location; }
    public void setLocation(StorageLocation location) { this.location = location; }

    @Override
    public boolean equals(Object o) { return this == o || (o instanceof LabSample && id != null && id.equals(((LabSample) o).id)); }

    @Override
    public int hashCode() { return LabSample.class.hashCode(); }
}
