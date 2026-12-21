package lk.carecode.careassay.web;

import java.io.Serializable;
import javax.ejb.EJB;
import javax.enterprise.context.SessionScoped;
import javax.inject.Named;
import lk.carecode.careassay.model.LabUser;
import lk.carecode.careassay.model.Role;
import lk.carecode.careassay.service.UserService;

/** Keeps only the user id. The user is read again each time, so that a removed role or a closed account has effect at once. */
@Named
@SessionScoped
public class CurrentUser implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private UserService users;
    private Long id;

    void set(LabUser user) { id = user.getId(); }

    public LabUser get() {
        if (id == null) {
            return null;
        }
        LabUser u = users.find(id);
        return u.isActive() ? u : null;
    }

    public LabUser getUser() { return get(); }

    public boolean is(String role) {
        LabUser u = get();
        return u != null && u.has(Role.valueOf(role));
    }
}
