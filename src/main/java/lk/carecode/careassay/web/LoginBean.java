package lk.carecode.careassay.web;

import java.net.InetAddress;
import java.net.UnknownHostException;
import javax.ejb.EJB;
import javax.enterprise.context.RequestScoped;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.inject.Inject;
import javax.inject.Named;
import javax.servlet.http.HttpServletRequest;
import lk.carecode.careassay.model.LabUser;
import lk.carecode.careassay.service.UserService;

@Named
@RequestScoped
public class LoginBean {

    @EJB
    private UserService users;
    @Inject
    private CurrentUser current;
    private String username;
    private String fullName;
    private String password;
    private String newPassword;
    private String repeated;

    public String login() {
        LabUser u = users.login(username, password, request().getRemoteAddr());
        if (u == null) {
            Messages.add(FacesMessage.SEVERITY_ERROR,
                    "The user name or password is not correct, or the account is locked for a short time");
            return null;
        }
        request().changeSessionId();
        current.set(u);
        return "/app/index?faces-redirect=true";
    }

    public String logout() {
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "/login?faces-redirect=true";
    }

    /** The first administrator is made on the server computer only. */
    public boolean isSetupPossible() {
        try {
            return !users.hasUsers() && InetAddress.getByName(request().getRemoteAddr()).isLoopbackAddress();
        } catch (UnknownHostException e) {
            return false;
        }
    }

    public String setup() {
        if (!isSetupPossible() || !same()) {
            return null;
        }
        return Messages.run(() -> users.createFirstAdmin(username, fullName, newPassword), null)
                ? "/login?faces-redirect=true" : null;
    }

    public String changePassword() {
        return same() && Messages.run(() -> users.changePassword(current.get().getId(), password, newPassword), null)
                ? "/app/index?faces-redirect=true" : null;
    }

    private boolean same() {
        if (newPassword != null && newPassword.equals(repeated)) {
            return true;
        }
        Messages.add(FacesMessage.SEVERITY_ERROR, "The two new passwords are not the same");
        return false;
    }

    private static HttpServletRequest request() {
        return (HttpServletRequest) FacesContext.getCurrentInstance().getExternalContext().getRequest();
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getNewPassword() { return newPassword; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }
    public String getRepeated() { return repeated; }
    public void setRepeated(String repeated) { this.repeated = repeated; }
}
