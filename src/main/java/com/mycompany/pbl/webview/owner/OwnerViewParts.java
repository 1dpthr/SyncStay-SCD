package com.mycompany.pbl.webview.owner;

import java.util.ArrayList;
import java.util.List;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.BuildingTransferRequest;
import com.mycompany.pbl.model.HostelRegistrationRequest;
import com.mycompany.pbl.utility.HostelLayoutUtils;
import com.mycompany.pbl.webview.Html;

public final class OwnerViewParts {
    private OwnerViewParts() {
    }

    public static String buildingCard(Building b, List<BuildingTransferRequest> pendingForBuilding) {
        List<BuildingTransferRequest> pending = pendingForBuilding != null ? pendingForBuilding : List.of();
        boolean hasWarden = b.getAssignedAdminId() != null && !b.getAssignedAdminId().isBlank();

        StringBuilder sb = new StringBuilder();
        sb.append("<div class=\"card\"");
        if (hasWarden) {
            sb.append(" style=\"border-left:4px solid #22c55e\"");
        } else if (!pending.isEmpty()) {
            sb.append(" style=\"border-left:4px solid #f59e0b\"");
        }
        sb.append(">");

        sb.append("<strong>").append(Html.esc(b.getBuildingName())).append("</strong> ");
        if ("Unassigned".equals(b.getHostelSide())) {
            sb.append("<span class=\"badge\">Type pending</span>");
        } else {
            sb.append("<span class=\"badge\">").append(Html.esc(b.getHostelSide())).append("</span>");
        }
        if (hasWarden) {
            sb.append(" <span class=\"badge\" style=\"background:#dcfce7;color:#166534\">Warden assigned</span>");
        } else if (!pending.isEmpty()) {
            sb.append(" <span class=\"badge badge-pending\">Request pending</span>");
        } else {
            sb.append(" <span class=\"badge\" style=\"background:#fef3c7;color:#92400e\">No warden</span>");
        }

        String loc = b.getLocation() != null ? b.getLocation() : "N/A";
        sb.append("<p>Location: ").append(Html.esc(loc)).append(", Rent/month: PKR ")
                .append(b.getRentPerMonth()).append("</p>");
        sb.append("<p>Floors: ").append(b.getTotalFloors())
                .append(" (max ").append(b.getRoomsPerFloor()).append(" rooms on busiest floor)</p>");

        if (hasWarden) {
            sb.append("<p><strong>Assigned warden:</strong> ").append(Html.esc(b.getAssignedAdminId())).append("</p>");
        }

        if (!pending.isEmpty()) {
            sb.append("<div style=\"margin-top:1rem;padding-top:1rem;border-top:1px solid var(--border)\">");
            sb.append("<p style=\"font-weight:600;margin-bottom:.5rem\">Pending warden requests</p>");
            for (BuildingTransferRequest r : pending) {
                sb.append(pendingRequestInline(r));
            }
            sb.append("</div>");
        }

        sb.append("</div>");
        return sb.toString();
    }

    private static String pendingRequestInline(BuildingTransferRequest r) {
        return """
                <div class="card" style="background:var(--surface-alt);margin-bottom:.5rem;padding:.75rem">
                  <p style="margin:0"><strong>%s</strong> requested <strong>%s</strong> side</p>
                </div>
                """.formatted(
                Html.esc(r.getRequestedByAdminName()),
                Html.esc(r.getRequestedHostelType() != null ? r.getRequestedHostelType() : "Boys/Girls"));
    }

    public static List<BuildingTransferRequest> pendingForBuilding(List<BuildingTransferRequest> all, String buildingId) {
        if (all == null || buildingId == null) {
            return List.of();
        }
        List<BuildingTransferRequest> result = new ArrayList<>();
        for (BuildingTransferRequest r : all) {
            if (buildingId.equals(r.getBuildingId())
                    && r.getStatus() == BuildingTransferRequest.Status.PENDING) {
                result.add(r);
            }
        }
        return result;
    }

    public static String transferRequestCard(BuildingTransferRequest r) {
        String statusLabel = r.getStatus() != null ? r.getStatus().name() : "PENDING";
        String statusNote = switch (statusLabel) {
            case "APPROVED" -> "Approved.";
            case "DECLINED" -> "Rejected.";
            default -> "Pending.";
        };
        StringBuilder sb = new StringBuilder();
        sb.append("<div class=\"card\"><p><strong>").append(Html.esc(r.getBuildingName()))
                .append("</strong> — warden <span>").append(Html.esc(r.getRequestedByAdminName()))
                .append("</span></p>");
        if (r.getRequestedHostelType() != null) {
            sb.append("<p>Requested side: <strong>").append(Html.esc(r.getRequestedHostelType()))
                    .append("</strong></p>");
        }
        sb.append("<span class=\"badge\">").append(Html.esc(statusLabel)).append("</span>");
        sb.append("<p style=\"color:var(--muted);font-size:0.85rem;margin-top:.5rem\">")
                .append(Html.esc(statusNote)).append("</p></div>");
        return sb.toString();
    }

    public static String hostelRegistrationCard(HostelRegistrationRequest r) {
        String loc = r.getLocation() != null ? r.getLocation() : "N/A";
        return "<div class=\"card\"><strong>" + Html.esc(r.getBuildingName())
                + "</strong><p>Side: " + Html.esc(r.getHostelSide())
                + ", Rent/month: PKR " + r.getRentPerMonth()
                + ", Location: " + Html.esc(loc) + "</p>"
                + "<p>Rooms: " + Html.esc(layoutDescription(r)) + "</p>"
                + "<span class=\"badge\">" + Html.esc(String.valueOf(r.getStatus()))
                + "</span></div>";
    }

    private static String layoutDescription(HostelRegistrationRequest r) {
        if (r.getFloorRoomLayout() != null && !r.getFloorRoomLayout().isBlank()) {
            return HostelLayoutUtils.describeLayout(r.getFloorRoomLayout());
        }
        return HostelLayoutUtils.describeLayout(
                HostelLayoutUtils.toLayout(java.util.Collections.nCopies(r.getFloors(), r.getRoomsPerFloor())));
    }
}
