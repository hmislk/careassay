package lk.carecode.careassay.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import javax.persistence.*;

/** Permanent record of each login attempt. It has no setters, and an update or a delete through JPA fails. */
@Entity
@Table(name = "login_event")
public class LoginEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 40)
    private String username;
    @Column(nullable = false)
    private boolean successful;
    @Column(nullable = false)
    private LocalDateTime doneAt;
    @Column(length = 60)
    private String address;

    protected LoginEvent() { }

    public LoginEvent(String username, boolean successful, LocalDateTime doneAt, String address) {
        this.username = username;
        this.successful = successful;
        this.doneAt = doneAt;
        this.address = address;
    }

    @PreUpdate
    @PreRemove
    void refuseChange() { throw new IllegalStateException("LoginEvent is a permanent record"); }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public boolean isSuccessful() { return successful; }
    public LocalDateTime getDoneAt() { return doneAt; }
    public String getAddress() { return address; }
}
