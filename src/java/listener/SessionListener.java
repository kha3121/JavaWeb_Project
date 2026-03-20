package listener;

import controller.LoginController;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import javax.servlet.ServletContext;
import javax.servlet.http.HttpSession;
import javax.servlet.http.HttpSessionEvent;
import javax.servlet.http.HttpSessionListener;
import model.Account;

public class SessionListener implements HttpSessionListener {
    public static final String CTX_ONLINE_COUNT = "onlineCount";

    @Override
    public void sessionCreated(HttpSessionEvent se) {
        try {
            ServletContext ctx = se.getSession().getServletContext();
            AtomicInteger count = null;
            Object existing = ctx.getAttribute(CTX_ONLINE_COUNT);
            if (existing instanceof AtomicInteger) {
                count = (AtomicInteger) existing;
            }
            if (count == null) {
                synchronized (ctx) {
                    Object again = ctx.getAttribute(CTX_ONLINE_COUNT);
                    if (again instanceof AtomicInteger) {
                        count = (AtomicInteger) again;
                    }
                    if (count == null) {
                        count = new AtomicInteger(0);
                        ctx.setAttribute(CTX_ONLINE_COUNT, count);
                    }
                }
            }
            count.incrementAndGet();
        } catch (Exception e) {
            // ignore
        }
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent se) {
        try {
            ServletContext ctx = se.getSession().getServletContext();
            Object o = ctx.getAttribute(CTX_ONLINE_COUNT);
            if (o instanceof AtomicInteger) {
                AtomicInteger count = (AtomicInteger) o;
                int v = count.decrementAndGet();
                if (v < 0) {
                    count.set(0);
                }
            }
        } catch (Exception e) {
            // ignore
        }
        try {
            HttpSession session = se.getSession();
            Account acc = (Account) session.getAttribute(LoginController.SESSION_ACCOUNT_KEY);
            if (acc == null) {
                return;
            }
            Object m = session.getServletContext().getAttribute(LoginController.CTX_ACCOUNT_TO_SESSION);
            if (m instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, String> accountToSession = (Map<String, String>) m;
                String existing = accountToSession.get(acc.getAccount());
                if (existing != null && existing.equals(session.getId())) {
                    accountToSession.remove(acc.getAccount());
                }
            }
        } catch (Exception e) {
            // ignore cleanup errors
        }
    }

}