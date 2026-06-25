package com.mycompany.pbl.webview.admin;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.BuildingTransferRequest;
import com.mycompany.pbl.utility.HostelUtils;
import com.mycompany.pbl.webview.AbstractJavaPageView;
import com.mycompany.pbl.webview.Html;
import com.mycompany.pbl.webview.PageLayout;
import jakarta.servlet.http.HttpServletRequest;

@Component
public class AdminHostelRequestsPageView extends AbstractJavaPageView {
    public AdminHostelRequestsPageView() {
        super("admin/hostel-requests");
    }

    @Override
    protected String buildHtml(Map<String, ?> model, HttpServletRequest request) {
        List<Building> myHostels = Html.model(model, "myHostels");
        List<BuildingTransferRequest> pendingOwnerRequests = Html.model(model, "pendingOwnerRequests");
        boolean canRequestHostel = Boolean.TRUE.equals(Html.model(model, "canRequestHostel"));
        List<Building> available = Html.model(model, "available");
        String wardenHostelSide = Html.model(model, "wardenHostelSide");

        StringBuilder content = new StringBuilder();
        content.append(PageLayout.alerts(model));

        if (!Html.isEmpty(myHostels)) {
            content.append("""
                    <div class="card" style="border-left:4px solid #22c55e">
                      <h3 style="margin:0 0 .5rem">Your Assigned Hostel</h3>
                      <p style="color:var(--muted);font-size:.85rem;margin-bottom:.75rem">
                        You can manage <strong>one building at a time</strong>.
                      </p>
                    """);
            for (Building b : myHostels) {
                content.append("<p><strong>").append(Html.esc(b.getBuildingName()))
                        .append("</strong> <span class=\"badge\">").append(Html.esc(b.getHostelSide()))
                        .append("</span> <span style=\"color:var(--muted)\">(").append(Html.esc(b.getBuildingId()))
                        .append(")</span></p>");
            }
            content.append("<a href=\"/admin/rooms\" class=\"btn btn-primary\" style=\"margin-top:.5rem\">Manage Rooms →</a></div>");
        }

        if (!Html.isEmpty(pendingOwnerRequests)) {
            content.append("<div style=\"margin-top:1.5rem\"><h3>Pending Platform Approval</h3>");
            for (BuildingTransferRequest p : pendingOwnerRequests) {
                content.append("<div class=\"card\" style=\"border-left:4px solid #f59e0b\">");
                content.append("<span class=\"badge\" style=\"background:#fef3c7;color:#92400e\">Waiting for admin</span>");
                content.append("<p style=\"margin:.5rem 0\"><strong>").append(Html.esc(p.getBuildingName()))
                        .append("</strong> — <span>").append(Html.esc(p.getRequestedHostelType())).append("</span></p></div>");
            }
            content.append("</div>");
        }

        if (canRequestHostel && Html.isEmpty(myHostels) && Html.isEmpty(pendingOwnerRequests)) {
            content.append("""
                    <div style="margin-top:1.5rem">
                      <h3>Request a Hostel to Manage</h3>
                      <p style="color:var(--muted);margin-bottom:1rem">
                        Hostels matching your gender are listed below.
                        You can only manage <strong>one building at a time</strong>.
                      </p>
                    """);
            if (wardenHostelSide != null && !wardenHostelSide.isBlank()) {
                content.append("<p style=\"color:var(--muted);font-size:.85rem;margin-bottom:1rem\">Your profile: <strong>")
                        .append(Html.esc(wardenHostelSide)).append("</strong> hostel warden only.</p>");
            }
            if (Html.isEmpty(available)) {
                content.append("<p style=\"color:var(--muted)\">No unassigned hostels available right now.</p>");
            } else {
                for (Building b : available) {
                    content.append("<div class=\"card\"><strong>").append(Html.esc(b.getBuildingName())).append("</strong> ");
                    if (b.getLocation() != null) {
                        content.append("<span style=\"color:var(--muted)\"> · ").append(Html.esc(b.getLocation())).append("</span>");
                    }
                    if ("Unassigned".equals(b.getHostelSide())) {
                        content.append(" <span class=\"badge\">Type set when selected</span>");
                    } else {
                        content.append(" <span class=\"badge\">").append(Html.esc(b.getHostelSide())).append("</span>");
                    }
                    content.append("<form method=\"post\" action=\"/admin/hostel-request\" style=\"margin-top:.75rem\">");
                    content.append("<input type=\"hidden\" name=\"buildingId\" value=\"").append(Html.esc(b.getBuildingId())).append("\"/>");
                    String requestType = wardenHostelSide;
                    if (requestType == null || requestType.isBlank()) {
                        requestType = HostelUtils.isHostelTypeAssigned(b.getHostelSide()) ? b.getHostelSide() : "Boys";
                    }
                    if ("Unassigned".equals(b.getHostelSide()) && wardenHostelSide != null && !wardenHostelSide.isBlank()) {
                        requestType = wardenHostelSide;
                    } else if (HostelUtils.isHostelTypeAssigned(b.getHostelSide())) {
                        requestType = b.getHostelSide();
                    }
                    content.append("<input type=\"hidden\" name=\"hostelType\" value=\"").append(Html.esc(requestType)).append("\"/>");
                    content.append("<p style=\"color:var(--muted);font-size:.85rem\">Request as <strong>")
                            .append(Html.esc(requestType)).append("</strong> hostel</p>");
                    content.append("<button class=\"btn btn-primary\" type=\"submit\" style=\"margin-top:.5rem\">Send Request to Admin</button></form></div>");
                }
            }
            content.append("</div>");
        }

        if (!canRequestHostel && Html.isEmpty(myHostels) && Html.isEmpty(pendingOwnerRequests)) {
            content.append("<p style=\"color:var(--muted);margin-top:1.5rem\">No unassigned hostels are available to request right now.</p>");
        }

        String header = """
                <header class="app-header">
                  <div class="logo">Manage Hostel Assignment</div>
                  <div class="header-actions">
                    %s
                    <a href="/admin/dashboard">← Dashboard</a>
                  </div>
                </header>
                """.formatted(PageLayout.themeToggle(model));

        return PageLayout.page(model, "Hostel Requests — Admin", header + "<div class=\"container\">" + content + "</div>");
    }
}
