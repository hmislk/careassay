package lk.carecode.careassay.web;

import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import lk.carecode.careassay.service.LabException;

final class Messages {

    private Messages() { }

    /** Runs one action and shows the result. Returns false when a laboratory rule stopped it. */
    static boolean run(Runnable action, String done) {
        try {
            action.run();
        } catch (LabException e) {
            add(FacesMessage.SEVERITY_ERROR, e.getMessage());
            return false;
        }
        if (done != null) {
            add(FacesMessage.SEVERITY_INFO, done);
        }
        return true;
    }

    static void add(FacesMessage.Severity severity, String text) {
        FacesContext.getCurrentInstance().addMessage(null, new FacesMessage(severity, text, null));
    }
}
