package lk.carecode.careassay.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import javax.persistence.*;

/** Permanent record. It has no setters, and an update or a delete through JPA fails. */
@Entity
@Table(name = "custody_event")
public class CustodyEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false)
    private LabSample sample;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CustodyAction action;
    @ManyToOne
    private StorageLocation fromLocation;
    @ManyToOne
    private StorageLocation toLocation;
    @ManyToOne(optional = false)
    private LabUser doneBy;
    @Column(nullable = false)
    private LocalDateTime doneAt;
    @Column(nullable = false, length = 500)
    private String reason;

    protected CustodyEvent() { }

    public CustodyEvent(LabSample sample, CustodyAction action, StorageLocation fromLocation, StorageLocation toLocation, LabUser doneBy, LocalDateTime doneAt, String reason) {
        this.sample = sample;
        this.action = action;
        this.fromLocation = fromLocation;
        this.toLocation = toLocation;
        this.doneBy = doneBy;
        this.doneAt = doneAt;
        this.reason = reason;
    }

    @PreUpdate
    @PreRemove
    void refuseChange() { throw new IllegalStateException("CustodyEvent is a permanent record"); }

    public Long getId() { return id; }
    public LabSample getSample() { return sample; }
    public CustodyAction getAction() { return action; }
    public StorageLocation getFromLocation() { return fromLocation; }
    public StorageLocation getToLocation() { return toLocation; }
    public LabUser getDoneBy() { return doneBy; }
    public LocalDateTime getDoneAt() { return doneAt; }
    public String getReason() { return reason; }
}
