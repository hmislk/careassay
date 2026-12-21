package lk.carecode.careassay.service;

import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.ejb.Singleton;

/** Prepares an empty database when the application starts. */
@Singleton
@javax.ejb.Startup
public class Startup {

    @EJB
    private NumberService numbers;

    @PostConstruct
    void start() { numbers.createSeries(); }
}
