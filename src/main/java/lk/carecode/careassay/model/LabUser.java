package lk.carecode.careassay.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.Set;
import javax.persistence.*;

@Entity
@Table(name = "lab_user")
public class LabUser implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 40)
    private String username;
    @Column(nullable = false)
    private String fullName;
    @Column(nullable = false)
    private boolean active = true;
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "lab_user_role")
    @Enumerated(EnumType.STRING)
    @Column(name = "role_name", length = 30)
    private Set<Role> roles = EnumSet.noneOf(Role.class);
    /** Never the password itself. */
    private String passwordHash;
    @Column(nullable = false)
    private boolean passwordChangeNeeded;
    @Column(nullable = false)
    private int failedLogins;
    private LocalDateTime lockedUntil;

    public Long getId() { return id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public Set<Role> getRoles() { return roles; }
    public void setRoles(Set<Role> roles) { this.roles = roles; }

    public boolean has(Role role) { return roles.contains(role); }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public boolean isPasswordChangeNeeded() { return passwordChangeNeeded; }
    public void setPasswordChangeNeeded(boolean passwordChangeNeeded) { this.passwordChangeNeeded = passwordChangeNeeded; }

    public int getFailedLogins() { return failedLogins; }
    public void setFailedLogins(int failedLogins) { this.failedLogins = failedLogins; }

    public LocalDateTime getLockedUntil() { return lockedUntil; }
    public void setLockedUntil(LocalDateTime lockedUntil) { this.lockedUntil = lockedUntil; }

    @Override
    public boolean equals(Object o) { return this == o || (o instanceof LabUser && id != null && id.equals(((LabUser) o).id)); }

    @Override
    public int hashCode() { return LabUser.class.hashCode(); }
}
