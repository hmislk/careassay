package lk.carecode.careassay.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.LockModeType;
import javax.persistence.PersistenceContext;
import lk.carecode.careassay.model.*;

/** Test orders and results. Order of work: enter, review, approve. */
@Stateless
public class ResultService {

    @PersistenceContext(unitName = "careassayPU")
    private EntityManager em;

    public ResultService() { }

    ResultService(EntityManager em) { this.em = em; }

    public TestOrder order(Long sampleId, TestMethod method, LabUser user) {
        Rules.role(user, Role.RECEPTION, Role.ANALYST);
        LabSample s = em.find(LabSample.class, sampleId, LockModeType.PESSIMISTIC_WRITE);
        Rules.check(s != null && (s.getStatus() == SampleStatus.REGISTERED || s.getStatus() == SampleStatus.RECEIVED),
                "Tests cannot be added to this sample");
        Rules.check(method != null && method.isActive(), "Select an active test");
        Long same = em.createQuery("select count(t) from TestOrder t where t.sample = :s and t.method = :m", Long.class)
                .setParameter("s", s).setParameter("m", method).getSingleResult();
        Rules.check(same == 0, "This sample already has this test");
        TestOrder t = new TestOrder();
        t.setSample(s);
        t.setMethod(method);
        em.persist(t);
        return t;
    }

    /** Enters or corrects a result. A correction needs a reason, and the earlier value stays in the history. */
    public TestOrder enter(Long orderId, BigDecimal value, LabUser user, String reason) {
        Rules.role(user, Role.ANALYST);
        Rules.check(value != null, "Enter a value");
        TestOrder t = locked(orderId);
        Rules.check(t.getSample().getStatus() == SampleStatus.RECEIVED, "Receive the sample first");
        Rules.check(t.getStatus() != ResultStatus.APPROVED, "An approved result cannot change");
        BigDecimal lod = t.getMethod().getDetectionLimit();
        boolean below = lod != null && value.compareTo(lod) < 0;
        LocalDateTime now = LocalDateTime.now();
        if (t.getStatus() != ResultStatus.ORDERED) {
            em.persist(new ResultChange(t, t.getResultValue(), value, t.isBelowDetection(), below, user, now,
                    Rules.text(reason, "Give a reason for the correction")));
        }
        t.setResultValue(value);
        t.setBelowDetection(below);
        applyLimit(t);
        t.setEnteredBy(user);
        t.setEnteredAt(now);
        t.setReviewedBy(null);
        t.setReviewedAt(null);
        t.setStatus(ResultStatus.ENTERED);
        return t;
    }

    public TestOrder review(Long orderId, LabUser user) {
        Rules.role(user, Role.REVIEWER);
        TestOrder t = locked(orderId);
        Rules.check(t.getStatus() == ResultStatus.ENTERED, "Only an entered result can be reviewed");
        Rules.check(!user.equals(t.getEnteredBy()), "A different person must review the result");
        t.setReviewedBy(user);
        t.setReviewedAt(LocalDateTime.now());
        t.setStatus(ResultStatus.REVIEWED);
        return t;
    }

    public TestOrder approve(Long orderId, LabUser user) {
        Rules.role(user, Role.APPROVER);
        TestOrder t = locked(orderId);
        Rules.check(t.getStatus() == ResultStatus.REVIEWED, "Only a reviewed result can be approved");
        Rules.check(!user.equals(t.getEnteredBy()), "The person who entered the result cannot approve it");
        t.setApprovedBy(user);
        t.setApprovedAt(LocalDateTime.now());
        t.setStatus(ResultStatus.APPROVED);
        return t;
    }

    public List<ResultChange> historyOf(Long orderId) {
        return em.createQuery("select c from ResultChange c where c.testOrder.id = :id order by c.id", ResultChange.class)
                .setParameter("id", orderId).getResultList();
    }

    /** Copies the limit to the result, so that a later change of the limit does not change this decision. */
    private void applyLimit(TestOrder t) {
        List<PermittedLimit> found = em.createQuery(
                "select l from PermittedLimit l where l.method = :m and l.matrix = :x", PermittedLimit.class)
                .setParameter("m", t.getMethod()).setParameter("x", t.getSample().getMatrix()).getResultList();
        BigDecimal min = found.isEmpty() ? null : found.get(0).getMinimum();
        BigDecimal max = found.isEmpty() ? null : found.get(0).getMaximum();
        t.setAppliedMinimum(min);
        t.setAppliedMaximum(max);
        t.setOutsideLimit(min == null && max == null ? null
                : (min != null && t.getResultValue().compareTo(min) < 0)
                || (max != null && t.getResultValue().compareTo(max) > 0));
    }

    private TestOrder locked(Long id) {
        TestOrder t = em.find(TestOrder.class, id, LockModeType.PESSIMISTIC_WRITE);
        Rules.check(t != null, "Record not found");
        return t;
    }
}
