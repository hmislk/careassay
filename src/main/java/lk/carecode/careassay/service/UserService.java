package lk.carecode.careassay.service;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.LockModeType;
import javax.persistence.PersistenceContext;
import lk.carecode.careassay.model.*;

/** Users, roles and login. */
@Stateless
public class UserService {

    static final int MAX_FAILURES = 5;
    static final int LOCK_MINUTES = 15;
    static final int MIN_PASSWORD = 10;

    @PersistenceContext(unitName = "careassayPU")
    private EntityManager em;

    public UserService() { }

    UserService(EntityManager em) { this.em = em; }

    public boolean hasUsers() {
        return em.createQuery("select count(u) from LabUser u", Long.class).getSingleResult() > 0;
    }

    /** Possible only before the first user exists. */
    public LabUser createFirstAdmin(String username, String fullName, String password) {
        Rules.check(!hasUsers(), "The first user already exists");
        return save(username, fullName, password, EnumSet.of(Role.ADMIN), false);
    }

    public LabUser create(LabUser admin, String username, String fullName, String password, Set<Role> roles) {
        Rules.role(admin, Role.ADMIN);
        return save(username, fullName, password, roles, true);
    }

    private LabUser save(String username, String fullName, String password, Set<Role> roles, boolean changeNeeded) {
        String name = Rules.text(username, "Enter the user name").toLowerCase();
        Rules.check(name.matches("[a-z0-9._-]{3,40}"), "The user name needs 3 to 40 letters, numbers, dots or hyphens");
        Rules.check(byName(name) == null, "This user name already exists");
        Rules.check(roles != null && !roles.isEmpty(), "Select at least one role");
        LabUser u = new LabUser();
        u.setUsername(name);
        u.setFullName(Rules.text(fullName, "Enter the full name"));
        u.setRoles(EnumSet.copyOf(roles));
        u.setPasswordHash(Passwords.hash(checked(password)));
        u.setPasswordChangeNeeded(changeNeeded);
        em.persist(u);
        return u;
    }

    /** Returns null when the login fails. It throws no exception, because that would remove the record of the failure. */
    public LabUser login(String username, String password, String address) {
        String name = username == null ? "" : username.trim().toLowerCase();
        LabUser u = byName(name);
        if (u != null) {
            em.lock(u, LockModeType.PESSIMISTIC_WRITE);
            em.refresh(u);
        }
        LocalDateTime now = LocalDateTime.now();
        boolean matches = Passwords.matches(password == null ? "" : password, u == null ? null : u.getPasswordHash());
        boolean locked = u != null && u.getLockedUntil() != null && u.getLockedUntil().isAfter(now);
        boolean ok = matches && !locked && u.isActive();
        em.persist(new LoginEvent(name.length() > 40 ? name.substring(0, 40) : name, ok, now, address));
        if (ok) {
            u.setFailedLogins(0);
            u.setLockedUntil(null);
            return u;
        }
        if (u != null && !locked) {
            u.setFailedLogins(u.getFailedLogins() + 1);
            if (u.getFailedLogins() >= MAX_FAILURES) {
                u.setFailedLogins(0);
                u.setLockedUntil(now.plusMinutes(LOCK_MINUTES));
            }
        }
        return null;
    }

    public void changePassword(Long userId, String current, String replacement) {
        LabUser u = find(userId);
        Rules.check(Passwords.matches(current == null ? "" : current, u.getPasswordHash()), "The current password is not correct");
        Rules.check(!checked(replacement).equals(current), "Use a different new password");
        u.setPasswordHash(Passwords.hash(replacement));
        u.setPasswordChangeNeeded(false);
    }

    public void resetPassword(LabUser admin, Long userId, String temporary) {
        Rules.role(admin, Role.ADMIN);
        LabUser u = find(userId);
        u.setPasswordHash(Passwords.hash(checked(temporary)));
        u.setPasswordChangeNeeded(true);
        u.setFailedLogins(0);
        u.setLockedUntil(null);
    }

    public void change(LabUser admin, Long userId, Set<Role> roles, boolean active) {
        Rules.role(admin, Role.ADMIN);
        Rules.check(roles != null && !roles.isEmpty(), "Select at least one role");
        Rules.check(!admin.getId().equals(userId) || (active && roles.contains(Role.ADMIN)),
                "You cannot remove your own administrator access");
        LabUser u = find(userId);
        u.setRoles(EnumSet.copyOf(roles));
        u.setActive(active);
    }

    public LabUser find(Long id) {
        LabUser u = em.find(LabUser.class, id);
        Rules.check(u != null, "User not found");
        return u;
    }

    public List<LabUser> all() {
        return em.createQuery("select u from LabUser u order by u.username", LabUser.class).getResultList();
    }

    public List<LoginEvent> recentLogins(LabUser admin) {
        Rules.role(admin, Role.ADMIN);
        return em.createQuery("select e from LoginEvent e order by e.id desc", LoginEvent.class).setMaxResults(100).getResultList();
    }

    private LabUser byName(String name) {
        return em.createQuery("select u from LabUser u where u.username = :n", LabUser.class)
                .setParameter("n", name).getResultStream().findFirst().orElse(null);
    }

    private static String checked(String password) {
        Rules.check(password != null && password.length() >= MIN_PASSWORD,
                "The password needs at least " + MIN_PASSWORD + " characters");
        return password;
    }
}
