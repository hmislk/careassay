package lk.carecode.careassay.service;

import javax.ejb.ApplicationException;

/** A laboratory rule was not met. The transaction is rolled back. */
@ApplicationException(rollback = true)
public class LabException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public LabException(String message) { super(message); }
}
