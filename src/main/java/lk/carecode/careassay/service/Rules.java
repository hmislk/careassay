package lk.carecode.careassay.service;

import java.util.Arrays;
import lk.carecode.careassay.model.LabUser;
import lk.carecode.careassay.model.Role;

final class Rules {

    private Rules() { }

    static void check(boolean ok, String message) {
        if (!ok) {
            throw new LabException(message);
        }
    }

    static String text(String value, String message) {
        check(value != null && !value.trim().isEmpty(), message);
        return value.trim();
    }

    static void role(LabUser user, Role... allowed) {
        check(user != null && user.isActive(), "An active user is necessary");
        check(Arrays.stream(allowed).anyMatch(user.getRoles()::contains),
                "The user needs one of these roles: " + Arrays.toString(allowed));
    }
}
