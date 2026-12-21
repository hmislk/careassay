package lk.carecode.careassay.service;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import lk.carecode.careassay.model.LabUser;
import lk.carecode.careassay.model.Role;
import org.junit.jupiter.api.*;

class UserServiceTest {

    private EntityManagerFactory emf;
    private LabUser admin;
    /** Random for each run. No password is kept in the source code. */
    private final String good = UUID.randomUUID().toString();
    private final String other = UUID.randomUUID().toString();

    private <T> T tx(Function<UserService, T> work) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            T result = work.apply(new UserService(em));
            em.getTransaction().commit();
            return result;
        } finally {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }
    }

    private void refused(String part, Function<UserService, Object> work) {
        LabException e = assertThrows(LabException.class, () -> tx(work));
        assertTrue(e.getMessage().contains(part), e.getMessage());
    }

    @BeforeEach
    void start() {
        emf = Persistence.createEntityManagerFactory("testPU", Map.of("javax.persistence.jdbc.url",
                "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=LEGACY;DB_CLOSE_DELAY=-1"));
        admin = tx(s -> s.createFirstAdmin("Admin", "First admin", good));
    }

    @AfterEach
    void stop() { emf.close(); }

    private LabUser login(String name, String password) { return tx(s -> s.login(name, password, "127.0.0.1")); }

    @Test
    void onlyOneFirstAdminAndOnlyAnAdminMakesUsers() {
        refused("already exists", s -> s.createFirstAdmin("second", "Second", good));
        LabUser analyst = tx(s -> s.create(admin, "ann", "Ann", good, EnumSet.of(Role.ANALYST)));
        assertTrue(analyst.isPasswordChangeNeeded());
        assertFalse(analyst.getPasswordHash().contains(good));
        refused("roles", s -> s.create(analyst, "bob", "Bob", good, EnumSet.of(Role.ADMIN)));
        refused("already exists", s -> s.create(admin, " ANN ", "Ann", good, EnumSet.of(Role.ANALYST)));
        refused("at least 10", s -> s.create(admin, "bob", "Bob", "short", EnumSet.of(Role.ANALYST)));
        refused("own administrator", s -> { s.change(admin, admin.getId(), EnumSet.of(Role.ANALYST), true); return null; });
    }

    @Test
    void fiveFailuresLockTheAccountAndAllAttemptsAreRecorded() {
        for (int i = 0; i < UserService.MAX_FAILURES; i++) {
            assertNull(login("admin", other));
        }
        assertNull(login("admin", good), "locked");
        assertNull(login("nobody", good));
        assertEquals(7, tx(s -> s.recentLogins(admin)).size());
        EntityManager em = emf.createEntityManager();
        em.getTransaction().begin();
        em.find(LabUser.class, admin.getId()).setLockedUntil(LocalDateTime.now().minusSeconds(1));
        em.getTransaction().commit();
        em.close();
        assertNotNull(login("ADMIN", good), "lock time is over");
    }

    @Test
    void closedAccountAndPasswordChange() {
        LabUser ann = tx(s -> s.create(admin, "ann", "Ann", good, EnumSet.of(Role.ANALYST)));
        refused("not correct", s -> { s.changePassword(ann.getId(), other, good); return null; });
        refused("different", s -> { s.changePassword(ann.getId(), good, good); return null; });
        tx(s -> { s.changePassword(ann.getId(), good, other); return null; });
        assertNull(login("ann", good));
        assertFalse(login("ann", other).isPasswordChangeNeeded());
        tx(s -> { s.change(admin, ann.getId(), EnumSet.of(Role.ANALYST), false); return null; });
        assertNull(login("ann", other));
    }
}
