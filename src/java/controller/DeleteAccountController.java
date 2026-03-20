/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/JSP_Servlet/Servlet.java to edit this template
 */
package controller;

import dao.DAOAccount;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import model.Account;

/**
 *
 * @author Gigabyte
 */
public class DeleteAccountController extends HttpServlet {
    private boolean isAdmin(Account acc) {
        return acc != null && acc.getRoleInSystem() == 1;
    }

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
        HttpSession session = request.getSession(false);
        Account accSession = (session == null) ? null : (Account) session.getAttribute("account");
        if (!isAdmin(accSession)) {
            response.sendRedirect(request.getContextPath() + "/MainController?action=product-list");
            return;
        }
        String account = request.getParameter("account");
        if (accSession != null && accSession.getAccount() != null && accSession.getAccount().equals(account)) {
            response.sendRedirect("account?msg=Cannot%20delete%20your%20current%20account");
            return;
        }
        DAOAccount dAOAccount = new DAOAccount();
        Account acc = dAOAccount.searchById(account);
        if (acc != null) {
            if (acc.getRoleInSystem() == 1 && dAOAccount.countAdmins() <= 1) {
                response.sendRedirect("account?msg=Cannot%20delete%20the%20last%20admin");
                return;
            }
            dAOAccount.delete(acc);
            response.sendRedirect("account");
        }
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
        processRequest(request, response);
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
        processRequest(request, response);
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
