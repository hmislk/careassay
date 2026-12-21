package lk.carecode.careassay.service;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.LockModeType;
import javax.persistence.PersistenceContext;
import lk.carecode.careassay.model.NumberSequence;

@Stateless
public class NumberService {

    public static final String REQUEST = "REQUEST";
    public static final String SAMPLE = "SAMPLE";

    @PersistenceContext(unitName = "careassayPU")
    private EntityManager em;

    public NumberService() { }

    NumberService(EntityManager em) { this.em = em; }

    /** Run once at installation, before users log in. */
    public void createSeries() {
        for (String name : new String[]{REQUEST, SAMPLE}) {
            if (em.find(NumberSequence.class, name) == null) {
                em.persist(new NumberSequence(name));
            }
        }
    }

    public String next(String series) {
        NumberSequence s = em.find(NumberSequence.class, series, LockModeType.PESSIMISTIC_WRITE);
        Rules.check(s != null, "The number series does not exist: " + series);
        return String.format("%s%07d", series.charAt(0), s.next());
    }
}
