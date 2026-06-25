package com.mycompany.pbl.webview.admin;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.Student;
import com.mycompany.pbl.webview.AbstractJavaPageView;
import com.mycompany.pbl.webview.Html;
import com.mycompany.pbl.webview.PageLayout;
import com.mycompany.pbl.webview.common.ViewParts;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class AdminPaymentsPageView extends AbstractJavaPageView {
    public AdminPaymentsPageView() {
        super("admin/payments");
    }

    @Override
    protected String buildHtml(Map<String, ?> model, HttpServletRequest request) {
        List<Building> buildings = Html.model(model, "buildings");
        List<Student> students = Html.model(model, "students");

        StringBuilder content = new StringBuilder();
        content.append(ViewParts.adminTabs("payments"));
        content.append(PageLayout.alerts(model));

        if (!Html.isEmpty(buildings)) {
            content.append("""
                    <div class="card">
                      <h3>Pay Monthly Hostel Rent</h3>
                      <p style="color:var(--muted);font-size:0.85rem">
                        Warden pays monthly rent set by owner. Split: <strong>20%% owner</strong>, <strong>80%% platform admin</strong>.
                      </p>
                      <form method="post" action="/admin/warden-payment" style="max-width:420px">
                        <label>Hostel</label>
                        <select name="hostelId" required>
                          <option value="">— Select hostel —</option>
                    """);
            for (Building b : buildings) {
                content.append("<option value=\"").append(Html.esc(b.getBuildingId())).append("\">")
                        .append(Html.esc(b.getBuildingName())).append(" — PKR ")
                        .append(b.getRentPerMonth()).append("/month</option>");
            }
            content.append("""
                        </select>
                        <label style="margin-top:0.75rem">Amount (leave default for full monthly rent)</label>
                        <input type="number" name="amount" min="0" step="0.01" placeholder="Monthly rent amount"/>
                        <label style="margin-top:0.75rem">Payment method</label>
                        <select name="paymentMethod">
                          <option value="Bank Transfer">Bank Transfer</option>
                          <option value="Cash">Cash</option>
                          <option value="Mobile Wallet">Mobile Wallet</option>
                          <option value="Card">Card</option>
                        </select>
                        <button class="btn btn-primary" type="submit" style="margin-top:0.75rem">Pay Monthly Rent</button>
                      </form>
                    </div>
                    """);
        }

        content.append("<h3 style=\"margin-top:2rem\">Student Room Payments</h3>");
        if (Html.isEmpty(students)) {
            content.append("<p style=\"color:var(--muted)\">No students with assigned rooms yet.</p>");
        } else {
            for (Student s : students) {
                String lastPay = s.getLastPaymentDate() != null ? s.getLastPaymentDate() : "-";
                content.append("<div class=\"card\"><strong>").append(Html.esc(s.getName())).append("</strong>");
                content.append("<p>Room: <span>").append(Html.esc(s.getAssignedRoomId())).append("</span></p>");
                content.append("<p>Paid: <span>").append(String.format("%.2f", s.getHostelFeePaid()))
                        .append("</span> · Due: <span>").append(String.format("%.2f", s.getOutstandingBalance()))
                        .append("</span></p>");
                content.append("<p>Status: <span>").append(Html.esc(s.getPaymentStatus()))
                        .append("</span> · Last payment: <span>").append(Html.esc(lastPay)).append("</span></p>");
                if (s.getOutstandingBalance() > 0) {
                    content.append("<form method=\"post\" action=\"/admin/resolve-payment\" style=\"display:grid;gap:0.75rem;max-width:420px;margin-top:0.75rem\">");
                    content.append("<input type=\"hidden\" name=\"studentId\" value=\"").append(Html.esc(s.getStudentId())).append("\"/>");
                    content.append("<label>Amount received<input type=\"number\" name=\"amount\" min=\"0.01\" step=\"0.01\" value=\"")
                            .append(s.getOutstandingBalance()).append("\" required/></label>");
                    content.append("""
                            <label>Payment method
                              <select name="paymentMethod">
                                <option value="Cash">Cash</option>
                                <option value="Bank Transfer">Bank Transfer</option>
                                <option value="Mobile Wallet">Mobile Wallet</option>
                                <option value="Card">Card</option>
                              </select>
                            </label>
                            <button class="btn btn-primary">Resolve Payment</button>
                            </form>
                            """);
                }
                content.append("</div>");
            }
        }

        String header = """
                <header class="app-header">
                  <div class="logo">Payments</div>
                  <div class="header-actions">
                    %s
                    <a href="/admin/dashboard">← Dashboard</a>
                  </div>
                </header>
                """.formatted(PageLayout.themeToggle(model));

        return PageLayout.page(model, "Payments — Admin", header + "<div class=\"container\">" + content + "</div>");
    }
}
