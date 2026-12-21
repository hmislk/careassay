package lk.carecode.careassay.service;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Function;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;
import lk.carecode.careassay.model.*;
import org.junit.jupiter.api.*;

class LabFlowTest {

    private EntityManagerFactory emf;
    private LabUser reception, analyst, reviewer, approver, everything;
    private Client client;
    private StorageLocation fridge, freezer;
    private TestMethod lead, ph;

    /** One unit of work, as in one EJB call. */
    private static final class Lab {
        final EntityManager em;
        final SampleService samples;
        final ResultService results;

        Lab(EntityManager em) {
            this.em = em;
            samples = new SampleService(em, new NumberService(em));
            results = new ResultService(em);
        }
    }

    private <T> T tx(Function<Lab, T> work) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            T result = work.apply(new Lab(em));
            em.getTransaction().commit();
            return result;
        } finally {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            em.close();
        }
    }

    private void refused(String part, Function<Lab, Object> work) {
        LabException e = assertThrows(LabException.class, () -> tx(work));
        assertTrue(e.getMessage().contains(part), e.getMessage());
    }

    @BeforeEach
    void start() {
        emf = Persistence.createEntityManagerFactory("testPU", Map.of("javax.persistence.jdbc.url",
                "jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=LEGACY;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=20000"));
        tx(l -> {
            new NumberService(l.em).createSeries();
            reception = user(l, "reception", Role.RECEPTION);
            analyst = user(l, "analyst", Role.ANALYST);
            reviewer = user(l, "reviewer", Role.REVIEWER);
            approver = user(l, "approver", Role.APPROVER);
            everything = user(l, "everything", Role.values());
            client = new Client();
            client.setName("Water board");
            l.em.persist(client);
            fridge = place(l, "Refrigerator 1");
            freezer = place(l, "Freezer 1");
            lead = method(l, "PB", "0.001");
            ph = method(l, "PH", null);
            limit(l, lead, null, "0.010");
            limit(l, ph, "6.5", "8.5");
            return null;
        });
    }

    @AfterEach
    void stop() { emf.close(); }

    private static LabUser user(Lab l, String name, Role... roles) {
        LabUser u = new LabUser();
        u.setUsername(name);
        u.setFullName(name);
        u.setRoles(EnumSet.copyOf(Arrays.asList(roles)));
        l.em.persist(u);
        return u;
    }

    private static StorageLocation place(Lab l, String name) {
        StorageLocation p = new StorageLocation();
        p.setName(name);
        l.em.persist(p);
        return p;
    }

    private static TestMethod method(Lab l, String code, String lod) {
        TestMethod m = new TestMethod();
        m.setCode(code);
        m.setName(code);
        m.setDetectionLimit(lod == null ? null : new BigDecimal(lod));
        l.em.persist(m);
        return m;
    }

    private static void limit(Lab l, TestMethod m, String min, String max) {
        PermittedLimit p = new PermittedLimit();
        p.setMethod(m);
        p.setMatrix(Matrix.DRINKING_WATER);
        p.setMinimum(min == null ? null : new BigDecimal(min));
        p.setMaximum(new BigDecimal(max));
        l.em.persist(p);
    }

    private TestRequest batch(int count) {
        TestRequest r = new TestRequest();
        r.setClient(client);
        for (int i = 0; i < count; i++) {
            LabSample s = new LabSample();
            s.setMatrix(Matrix.DRINKING_WATER);
            s.setDescription("Tap water " + i);
            r.getSamples().add(s);
        }
        return tx(l -> l.samples.submit(r));
    }

    private Long receivedSample() {
        TestRequest r = batch(1);
        Long id = r.getSamples().get(0).getId();
        tx(l -> l.samples.accept(r.getId(), reception));
        tx(l -> l.samples.receive(id, reception, "Good", new BigDecimal("4.5"), fridge));
        return id;
    }

    private Long order(Long sampleId, TestMethod m) {
        return tx(l -> l.results.order(sampleId, m, analyst)).getId();
    }

    private TestOrder enter(Long id, String value) {
        return tx(l -> l.results.enter(id, new BigDecimal(value), analyst, "Correction"));
    }

    @Test
    void sampleNeedsNoPatientAndFollowsTheReceiptOrder() {
        TestRequest r = batch(2);
        Long first = r.getSamples().get(0).getId();
        Long second = r.getSamples().get(1).getId();
        refused("Accept the request", l -> l.samples.receive(first, reception, "Good", null, fridge));
        refused("roles", l -> l.samples.accept(r.getId(), analyst));
        tx(l -> l.samples.accept(r.getId(), reception));
        refused("already has a decision", l -> l.samples.reject(r.getId(), reception, "Late"));
        refused("condition", l -> l.samples.receive(first, reception, " ", null, fridge));
        refused("reason", l -> l.samples.rejectSample(second, reception, ""));
        tx(l -> l.samples.rejectSample(second, reception, "Broken bottle"));
        refused("already received or rejected", l -> l.samples.receive(second, reception, "Good", null, fridge));
        assertEquals(SampleStatus.RECEIVED, tx(l -> l.samples.receive(first, reception, "Good", null, fridge)).getStatus());
    }

    @Test
    void custodyRecordsEachMovementAndCannotChange() {
        Long id = receivedSample();
        refused("already in this location", l -> l.samples.move(id, analyst, fridge, "Test"));
        tx(l -> l.samples.move(id, analyst, freezer, "Long storage"));
        Long order = order(id, lead);
        refused("Approve all results", l -> l.samples.dispose(id, approver, "Finished"));
        enter(order, "0.002");
        tx(l -> l.results.review(order, reviewer));
        tx(l -> l.results.approve(order, approver));
        tx(l -> l.samples.dispose(id, approver, "Finished"));
        refused("Only a received sample", l -> l.samples.move(id, analyst, fridge, "Again"));
        List<CustodyEvent> events = tx(l -> l.samples.custodyOf(id));
        assertEquals(3, events.size());
        assertEquals(fridge, events.get(1).getFromLocation());
        assertEquals(freezer, events.get(1).getToLocation());
        assertEquals(CustodyAction.DISPOSED, events.get(2).getAction());
        assertThrows(RuntimeException.class, () -> tx(l -> {
            l.em.remove(l.em.find(CustodyEvent.class, events.get(0).getId()));
            return null;
        }));
        assertEquals(3, tx(l -> l.samples.custodyOf(id)).size());
    }

    @Test
    void limitsAreAppliedAtTheirEdges() {
        Long id = receivedSample();
        Long pb = order(id, lead);
        Long acid = order(id, ph);
        assertFalse(enter(pb, "0.010").getOutsideLimit());
        assertTrue(enter(pb, "0.0101").getOutsideLimit());
        assertTrue(enter(pb, "0.0009").isBelowDetection());
        assertFalse(enter(pb, "0.001").isBelowDetection());
        assertTrue(enter(acid, "6.49").getOutsideLimit());
        assertFalse(enter(acid, "6.5").getOutsideLimit());
        assertTrue(enter(acid, "8.51").getOutsideLimit());
        refused("already has this test", l -> l.results.order(id, lead, analyst));
    }

    @Test
    void laterLimitChangeDoesNotChangeAnEarlierDecision() {
        Long order = order(receivedSample(), lead);
        enter(order, "0.008");
        tx(l -> {
            l.em.createQuery("select p from PermittedLimit p where p.method = :m", PermittedLimit.class)
                    .setParameter("m", lead).getSingleResult().setMaximum(new BigDecimal("0.005"));
            return null;
        });
        TestOrder t = tx(l -> l.em.find(TestOrder.class, order));
        assertFalse(t.getOutsideLimit());
        assertEquals(0, new BigDecimal("0.010").compareTo(t.getAppliedMaximum()));
    }

    @Test
    void differentPeopleEnterReviewAndApprove() {
        Long order = order(receivedSample(), lead);
        refused("reviewed", l -> l.results.approve(order, approver));
        tx(l -> l.results.enter(order, new BigDecimal("0.002"), everything, null));
        refused("different person", l -> l.results.review(order, everything));
        tx(l -> l.results.review(order, reviewer));
        refused("cannot approve", l -> l.results.approve(order, everything));
        refused("reason", l -> l.results.enter(order, new BigDecimal("0.003"), analyst, null));
        TestOrder corrected = enter(order, "0.003");
        assertEquals(ResultStatus.ENTERED, corrected.getStatus());
        assertNull(corrected.getReviewedBy());
        List<ResultChange> history = tx(l -> l.results.historyOf(order));
        assertEquals(1, history.size());
        assertEquals(0, new BigDecimal("0.002").compareTo(history.get(0).getOldValue()));
        tx(l -> l.results.review(order, reviewer));
        tx(l -> l.results.approve(order, approver));
        refused("approved result cannot change", l -> l.results.enter(order, BigDecimal.ONE, analyst, "Late"));
    }

    @Test
    void tenUsersRegisterThreeHundredSamplesWithUniqueNumbers() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(10);
        CountDownLatch go = new CountDownLatch(1);
        List<Future<TestRequest>> jobs = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            jobs.add(pool.submit(() -> {
                go.await();
                return batch(30);
            }));
        }
        go.countDown();
        Set<String> sampleNumbers = new HashSet<>();
        Set<String> requestNumbers = new HashSet<>();
        for (Future<TestRequest> j : jobs) {
            TestRequest r = j.get(50, TimeUnit.SECONDS);
            requestNumbers.add(r.getRequestNumber());
            r.getSamples().forEach(s -> sampleNumbers.add(s.getSampleNumber()));
        }
        pool.shutdown();
        assertEquals(10, requestNumbers.size());
        assertEquals(300, sampleNumbers.size());
        Long saved = tx(l -> l.em.createQuery("select count(s) from LabSample s", Long.class).getSingleResult());
        assertEquals(300, saved.intValue());
    }
}
