package lk.carecode.careassay.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import javax.ejb.EJB;
import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.LockModeType;
import javax.persistence.PersistenceContext;
import lk.carecode.careassay.model.*;

/** Requests, sample receipt, storage and chain of custody. */
@Stateless
public class SampleService {

    @PersistenceContext(unitName = "careassayPU")
    private EntityManager em;
    @EJB
    private NumberService numbers;

    public SampleService() { }

    SampleService(EntityManager em, NumberService numbers) {
        this.em = em;
        this.numbers = numbers;
    }

    /** Saves a batch of samples from one client. */
    public TestRequest submit(TestRequest request) {
        Rules.check(request.getClient() != null && request.getClient().isActive(), "Select an active client");
        Rules.check(!request.getSamples().isEmpty(), "Add at least one sample");
        for (LabSample s : request.getSamples()) {
            Rules.check(s.getMatrix() != null, "Select the matrix of each sample");
            Rules.text(s.getDescription(), "Describe each sample");
            s.setRequest(request);
            s.setStatus(SampleStatus.REGISTERED);
            s.setSampleNumber(numbers.next(NumberService.SAMPLE));
        }
        request.setStatus(RequestStatus.SUBMITTED);
        request.setSubmittedAt(LocalDateTime.now());
        request.setRequestNumber(numbers.next(NumberService.REQUEST));
        em.persist(request);
        return request;
    }

    public TestRequest accept(Long requestId, LabUser user) {
        return decide(requestId, user, RequestStatus.ACCEPTED, null);
    }

    public TestRequest reject(Long requestId, LabUser user, String reason) {
        return decide(requestId, user, RequestStatus.REJECTED, Rules.text(reason, "Give a reason"));
    }

    private TestRequest decide(Long requestId, LabUser user, RequestStatus status, String reason) {
        Rules.role(user, Role.RECEPTION);
        TestRequest r = locked(TestRequest.class, requestId);
        Rules.check(r.getStatus() == RequestStatus.SUBMITTED, "This request already has a decision");
        r.setStatus(status);
        r.setRejectionReason(reason);
        r.setDecidedBy(user);
        r.setDecidedAt(LocalDateTime.now());
        return r;
    }

    public LabSample receive(Long sampleId, LabUser user, String condition, BigDecimal temperature, StorageLocation to) {
        Rules.role(user, Role.RECEPTION);
        LabSample s = locked(LabSample.class, sampleId);
        Rules.check(s.getRequest().getStatus() == RequestStatus.ACCEPTED, "Accept the request first");
        Rules.check(s.getStatus() == SampleStatus.REGISTERED, "This sample is already received or rejected");
        checkLocation(to);
        s.setConditionAtReceipt(Rules.text(condition, "Record the condition of the sample"));
        s.setTemperatureAtReceipt(temperature);
        s.setStatus(SampleStatus.RECEIVED);
        s.setReceivedBy(user);
        s.setReceivedAt(LocalDateTime.now());
        custody(s, CustodyAction.RECEIVED, to, user, "Received");
        return s;
    }

    public LabSample rejectSample(Long sampleId, LabUser user, String reason) {
        Rules.role(user, Role.RECEPTION);
        LabSample s = locked(LabSample.class, sampleId);
        Rules.check(s.getStatus() == SampleStatus.REGISTERED, "This sample is already received or rejected");
        s.setRejectionReason(Rules.text(reason, "Give a reason"));
        s.setStatus(SampleStatus.REJECTED);
        return s;
    }

    public LabSample move(Long sampleId, LabUser user, StorageLocation to, String reason) {
        Rules.role(user, Role.RECEPTION, Role.ANALYST);
        LabSample s = locked(LabSample.class, sampleId);
        Rules.check(s.getStatus() == SampleStatus.RECEIVED, "Only a received sample can move");
        checkLocation(to);
        Rules.check(!to.equals(s.getLocation()), "The sample is already in this location");
        custody(s, CustodyAction.MOVED, to, user, Rules.text(reason, "Give a reason"));
        return s;
    }

    public LabSample dispose(Long sampleId, LabUser user, String reason) {
        Rules.role(user, Role.APPROVER);
        LabSample s = locked(LabSample.class, sampleId);
        Rules.check(s.getStatus() == SampleStatus.RECEIVED, "Only a received sample can be disposed of");
        Long open = em.createQuery("select count(t) from TestOrder t where t.sample = :s and t.status <> :a", Long.class)
                .setParameter("s", s).setParameter("a", ResultStatus.APPROVED).getSingleResult();
        Rules.check(open == 0, "Approve all results first");
        custody(s, CustodyAction.DISPOSED, null, user, Rules.text(reason, "Give a reason"));
        s.setStatus(SampleStatus.DISPOSED);
        return s;
    }

    public List<CustodyEvent> custodyOf(Long sampleId) {
        return em.createQuery("select e from CustodyEvent e where e.sample.id = :id order by e.id", CustodyEvent.class)
                .setParameter("id", sampleId).getResultList();
    }

    private void custody(LabSample s, CustodyAction action, StorageLocation to, LabUser user, String reason) {
        em.persist(new CustodyEvent(s, action, s.getLocation(), to, user, LocalDateTime.now(), reason));
        s.setLocation(to);
    }

    private static void checkLocation(StorageLocation to) {
        Rules.check(to != null && to.isActive(), "Select an active storage location");
    }

    private <T> T locked(Class<T> type, Long id) {
        T found = em.find(type, id, LockModeType.PESSIMISTIC_WRITE);
        Rules.check(found != null, "Record not found");
        return found;
    }
}
