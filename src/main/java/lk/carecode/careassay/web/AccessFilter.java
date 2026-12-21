package lk.carecode.careassay.web;

import java.io.IOException;
import javax.inject.Inject;
import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import lk.carecode.careassay.model.LabUser;

/** All pages in /app need a login. A temporary password must be changed first. */
@WebFilter("/app/*")
public class AccessFilter implements Filter {

    @Inject
    private CurrentUser current;

    @Override
    public void doFilter(ServletRequest rq, ServletResponse rs, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) rq;
        HttpServletResponse response = (HttpServletResponse) rs;
        response.setHeader("Cache-Control", "no-store");
        LabUser user = current.get();
        if (user == null) {
            redirect(request, response, "/login.xhtml");
        } else if (user.isPasswordChangeNeeded() && !request.getServletPath().equals("/app/password.xhtml")) {
            redirect(request, response, "/app/password.xhtml");
        } else {
            chain.doFilter(rq, rs);
        }
    }

    private static void redirect(HttpServletRequest request, HttpServletResponse response, String page) throws IOException {
        String url = request.getContextPath() + page;
        if ("partial/ajax".equals(request.getHeader("Faces-Request"))) {
            response.setContentType("text/xml");
            response.getWriter().write("<?xml version=\"1.0\" encoding=\"UTF-8\"?><partial-response><redirect url=\"" + url
                    + "\"/></partial-response>");
        } else {
            response.sendRedirect(url);
        }
    }
}
