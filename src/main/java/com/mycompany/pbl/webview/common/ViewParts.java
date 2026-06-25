package com.mycompany.pbl.webview.common;

import java.util.Collection;
import java.util.List;

import com.mycompany.pbl.webview.Html;

public final class ViewParts {
    private ViewParts() {
    }

    public static String checked(boolean value) {
        return value ? " checked" : "";
    }

    public static String selected(boolean value) {
        return value ? " selected" : "";
    }

    public static String activeClass(String current, String tab) {
        return tab.equals(current) ? " class=\"active\"" : "";
    }

    public static String formatDecimal(double value, int minFrac, int maxFrac) {
        if (maxFrac <= 0) {
            return String.valueOf(Math.round(value));
        }
        return String.format("%." + maxFrac + "f", value);
    }

    public static boolean contains(Collection<String> selected, String skill) {
        return selected != null && selected.contains(skill);
    }

    @SuppressWarnings("unchecked")
    public static List<String> stringList(Object obj) {
        if (obj instanceof List<?> list) {
            return (List<String>) list;
        }
        return List.of();
    }

    public static String skillCategory(String prefix, Collection<String> selected,
                                       String categoryName, List<String> skills) {
        StringBuilder sb = new StringBuilder();
        sb.append("<p class=\"skill-category\">").append(Html.esc(categoryName)).append("</p>");
        sb.append("<div class=\"skill-checkbox-grid\">");
        for (String sk : skills) {
            sb.append("<label class=\"skill-check-label\">");
            sb.append("<input type=\"checkbox\" name=\"").append(Html.esc(prefix)).append("\" value=\"")
                    .append(Html.esc(sk)).append("\"").append(checked(contains(selected, sk))).append("/>");
            sb.append("<span>").append(Html.esc(sk)).append("</span></label>");
        }
        sb.append("</div>");
        return sb.toString();
    }

    public static String adminTabs(String activeTab) {
        return """
                <nav class="tabs">
                  %s
                  %s
                  %s
                  %s
                  %s
                  %s
                </nav>
                """.formatted(
                adminTab("/admin/dashboard", "overview", activeTab, "Overview"),
                adminTab("/admin/requests", "requests", activeTab, "Requests"),
                adminTab("/admin/rooms", "rooms", activeTab, "Rooms"),
                adminTab("/admin/students", "students", activeTab, "Students"),
                adminTab("/admin/payments", "payments", activeTab, "Payments"),
                adminTab("/admin/hostel-requests", "hostel-requests", activeTab, "My Hostels"));
    }

    private static String adminTab(String href, String id, String active, String label) {
        return "<a href=\"" + href + "\"" + activeClass(active, id) + ">" + label + "</a>";
    }

    public static String joinComma(List<String> items) {
        if (items == null || items.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(Html.esc(items.get(i)));
        }
        return sb.toString();
    }
}
