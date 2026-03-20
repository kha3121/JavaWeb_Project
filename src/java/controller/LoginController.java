/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import dao.DAOAccount;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.ServletContext;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Account;

/**
 *
 * @author Gigabyte
 */
public class LoginController extends HttpServlet {

    public static final String CTX_ACCOUNT_TO_SESSION = "accountToSessionId";
    public static final String SESSION_ACCOUNT_KEY = "account";

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
    }

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /**
     * Handles the HTTP <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String nextAction = request.getParameter("nextAction");
        if (nextAction != null && !nextAction.trim().isEmpty()) {
            request.setAttribute("nextAction", nextAction);
        }
        RequestDispatcher rd = request.getRequestDispatcher("/view/login.jsp");
        rd.forward(request, response);
    }

    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String account = request.getParameter("account");
        String pass = request.getParameter("pass");
        String nextAction = request.getParameter("nextAction");
        Account acc = new DAOAccount().getLogin(account, pass);
        if (acc != null) {
            HttpSession session = request.getSession();

            ServletContext ctx = request.getServletContext();
            Map<String, String> accountToSession;
            Object existingAttr = ctx.getAttribute(CTX_ACCOUNT_TO_SESSION);
            if (existingAttr instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<String, String> typed = (Map<String, String>) existingAttr;
                accountToSession = typed;
            } else {
                accountToSession = new ConcurrentHashMap<>();
                ctx.setAttribute(CTX_ACCOUNT_TO_SESSION, accountToSession);
            }

            String existing = accountToSession.get(acc.getAccount());
            if (existing != null && !existing.equals(session.getId())) {
                request.setAttribute("error", "This account is already logged in on another browser/device.");
                request.getRequestDispatcher("/view/login.jsp").forward(request, response);
                return;
            }

            accountToSession.put(acc.getAccount(), session.getId());
            session.setAttribute(SESSION_ACCOUNT_KEY, acc);
            if (nextAction != null && !nextAction.trim().isEmpty()) {
                response.sendRedirect("MainController?action=" + java.net.URLEncoder.encode(nextAction, "UTF-8"));
            } else {
                response.sendRedirect("MainController?action=account-list");
            }
        } else {
            request.setAttribute("error", "Error account or pass (or deactivated)!");
            if (nextAction != null && !nextAction.trim().isEmpty()) {
                request.setAttribute("nextAction", nextAction);
            }
            request.getRequestDispatcher("/view/login.jsp").forward(request, response);
        }
    }

    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

}
