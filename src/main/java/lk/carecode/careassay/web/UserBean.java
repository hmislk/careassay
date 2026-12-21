package lk.carecode.careassay.web;

import java.io.Serializable;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.stream.Collectors;
import javax.annotation.PostConstruct;
import javax.ejb.EJB;
import javax.faces.view.ViewScoped;
import javax.inject.Inject;
import javax.inject.Named;
import lk.carecode.careassay.model.LabUser;
import lk.carecode.careassay.model.LoginEvent;
import lk.carecode.careassay.model.Role;
import lk.carecode.careassay.service.UserService;

@Named
@ViewScoped
public class UserBean implements Serializable {

    private static final long serialVersionUID = 1L;

    @EJB
    private UserService users;
    @Inject
    private CurrentUser current;
    private List<LabUser> list;
    private Long editedId;
    private String username;
    private String fullName;
    private String password;
    private boolean active = true;
    private String[] roles = {};

    @PostConstruct
    void load() { list = users.all(); }

    public void edit(LabUser u) {
        editedId = u.getId();
        username = u.getUsername();
        fullName = u.getFullName();
        active = u.isActive();
        roles = u.getRoles().stream().map(Role::name).toArray(String[]::new);
        password = null;
    }

    public void clear() {
        editedId = null;
        username = fullName = password = null;
        active = true;
        roles = new String[]{};
    }

    public void save() {
        EnumSet<Role> chosen = Arrays.stream(roles).map(Role::valueOf)
                .collect(Collectors.toCollection(() -> EnumSet.noneOf(Role.class)));
        boolean ok = Messages.run(() -> {
            if (editedId == null) {
                users.create(current.get(), username, fullName, password, chosen);
            } else {
                users.change(current.get(), editedId, chosen, active);
            }
        }, "Saved");
        if (ok) {
            clear();
            load();
        }
    }

    public void resetPassword() {
        if (Messages.run(() -> users.resetPassword(current.get(), editedId, password), "Temporary password saved")) {
            clear();
        }
    }

    public List<LoginEvent> getLogins() { return users.recentLogins(current.get()); }
    public Role[] getAllRoles() { return Role.values(); }
    public List<LabUser> getList() { return list; }
    public Long getEditedId() { return editedId; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public String[] getRoles() { return roles; }
    public void setRoles(String[] roles) { this.roles = roles; }
}
