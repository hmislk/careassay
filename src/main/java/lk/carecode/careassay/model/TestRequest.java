package lk.carecode.careassay.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import javax.persistence.*;

@Entity
@Table(name = "test_request")
public class TestRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 40)
    private String requestNumber;
    @ManyToOne(optional = false)
    private Client client;
    private String clientReference;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private RequestStatus status = RequestStatus.SUBMITTED;
    @Column(nullable = false)
    private LocalDateTime submittedAt;
    @ManyToOne
    private LabUser decidedBy;
    private LocalDateTime decidedAt;
    @Column(length = 500)
    private String rejectionReason;
    @OneToMany(mappedBy = "request", cascade = CascadeType.PERSIST)
    @OrderBy("id")
    private List<LabSample> samples = new ArrayList<>();

    public Long getId() { return id; }

    public String getRequestNumber() { return requestNumber; }
    public void setRequestNumber(String requestNumber) { this.requestNumber = requestNumber; }

    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }

    public String getClientReference() { return clientReference; }
    public void setClientReference(String clientReference) { this.clientReference = clientReference; }

    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }

    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }

    public LabUser getDecidedBy() { return decidedBy; }
    public void setDecidedBy(LabUser decidedBy) { this.decidedBy = decidedBy; }

    public LocalDateTime getDecidedAt() { return decidedAt; }
    public void setDecidedAt(LocalDateTime decidedAt) { this.decidedAt = decidedAt; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }

    public List<LabSample> getSamples() { return samples; }
    public void setSamples(List<LabSample> samples) { this.samples = samples; }

    @Override
    public boolean equals(Object o) { return this == o || (o instanceof TestRequest && id != null && id.equals(((TestRequest) o).id)); }

    @Override
    public int hashCode() { return TestRequest.class.hashCode(); }
}
