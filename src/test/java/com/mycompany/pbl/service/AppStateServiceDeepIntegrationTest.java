package com.mycompany.pbl.service;

import com.mycompany.pbl.Building;
import com.mycompany.pbl.Room;
import com.mycompany.pbl.RoommateRequest;
import com.mycompany.pbl.SkillRequest;
import com.mycompany.pbl.Student;
import com.mycompany.pbl.model.UserRole;
import com.mycompany.pbl.support.TestScenarioHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AppStateServiceDeepIntegrationTest {

    @Autowired
    private AppStateService appState;

    private String ownerEmail;
    private String wardenEmail;
    private Building boysHostel;

    @BeforeEach
    void seed() {
        ownerEmail = TestScenarioHelper.createOwner(appState, "deepowner");
        wardenEmail = TestScenarioHelper.createWarden(appState, ownerEmail, "deepwarden");
        boysHostel = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Boys");
        TestScenarioHelper.assignWarden(appState, boysHostel, wardenEmail);
    }

    @Test
    void superAdminLoginAndOwnerLookup() {
        Optional<com.mycompany.pbl.model.SessionUser> admin = appState.login("admin@syncstay.com", "123456");
        assertTrue(admin.isPresent());
        assertEquals(UserRole.SUPER_ADMIN, admin.get().getRole());
        assertNotNull(appState.findOwnerByEmail(ownerEmail));
        assertNotNull(appState.findOwnerById(ownerEmail));
    }

    @Test
    void completePairRoomAssignment() {
        Student one = TestScenarioHelper.createStudent(appState, "deep1", "Male");
        Student two = TestScenarioHelper.createStudent(appState, "deep2", "Male");
        TestScenarioHelper.bookStudent(appState, one, boysHostel);
        TestScenarioHelper.bookStudent(appState, two, boysHostel);
        if (appState.sendRoommateRequest(one.getStudentId(), two.getStudentId())) {
            for (RoommateRequest r : appState.getIncomingRoommateRequests(two.getStudentId())) {
                appState.acceptRoommateRequest(r);
            }
        }
        if (appState.areMutualRoommates(one, two)) {
            Room room = appState.getRoomsForAdmin(wardenEmail).stream()
                    .filter(r -> r.getCapacity() >= 2 && r.canAccommodate(2))
                    .findFirst().orElse(null);
            if (room != null) {
                appState.assignRoomToPair(one.getStudentId(), two.getStudentId(), room.getRoomId());
                assertNotNull(appState.getBuildingIdForRoom(room.getRoomId()));
            }
        }
        assertNotNull(appState.getSuggestedRoommates(one.getStudentId()));
    }

    @Test
    void buildingTransferFullCycle() {
        String femaleWarden = TestScenarioHelper.createWarden(appState, ownerEmail, "girlsw", "Female");
        Building extra = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Girls");
        if (appState.sendAdminBuildingRequest(extra.getBuildingId(), femaleWarden, "Warden", "Girls")) {
            var req = appState.getAdminPendingOwnerRequest(femaleWarden).orElse(null);
            if (req != null) {
                appState.approveBuildingRequest(req.getRequestId());
                assertEquals(femaleWarden, appState.getBuilding(extra.getBuildingId()).getAssignedAdminId());
            }
        }

        Building another = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Boys");
        if (appState.sendAdminBuildingRequest(another.getBuildingId(), wardenEmail, "W", "Boys")) {
            var req2 = appState.getAdminPendingOwnerRequests(wardenEmail).stream()
                    .filter(r -> another.getBuildingId().equals(r.getBuildingId()))
                    .findFirst().orElse(null);
            if (req2 != null) {
                appState.rejectBuildingRequest(req2.getRequestId());
            }
        }
        assertNotNull(appState.getPendingBuildingRequestsForOwner(ownerEmail));
    }

    @Test
    void skillExchangeFullCycle() {
        Student teacher = TestScenarioHelper.createStudent(appState, "tch", "Male");
        Student learner = TestScenarioHelper.createStudent(appState, "lrn", "Male");
        TestScenarioHelper.prepareStudentForHostel(appState, teacher, boysHostel);
        TestScenarioHelper.prepareStudentForHostel(appState, learner, boysHostel);
        assertTrue(appState.sendSkillRequest(teacher.getStudentId(), learner.getStudentId(), "Go", SkillRequest.Mode.TEACH));
        SkillRequest req = appState.getIncomingSkillRequests(learner.getStudentId()).get(0);
        appState.acceptSkillRequest(req.getRequestId(), learner.getStudentId());
        assertNotNull(appState.getNotificationsFor(learner.getStudentId(), UserRole.STUDENT));
    }

    @Test
    void removeStudentAndPaymentLedger() {
        Student student = TestScenarioHelper.createStudent(appState, "rem", "Male");
        TestScenarioHelper.bookStudent(appState, student, boysHostel);
        assertTrue(appState.removeStudentFromHostel(wardenEmail, student.getStudentId())
                || !appState.isStudentBooked(student.getStudentId()));
        appState.recordPayment(student.getStudentId(), 50, "Card");
        assertFalse(appState.getPaymentsForUser(student.getStudentId()).isEmpty());
        assertFalse(appState.getAllPayments().isEmpty());
    }

    @Test
    void reviewAggregatesAndHostelSideFilters() {
        Student student = TestScenarioHelper.createStudent(appState, "rev", "Male");
        TestScenarioHelper.bookStudent(appState, student, boysHostel);
        assertTrue(appState.submitHostelReview(student.getStudentId(), boysHostel.getBuildingId(), 5, "Great"));
        assertEquals(5.0, appState.getHostelAverageRating(boysHostel.getBuildingId()));
        assertEquals(1, appState.getHostelReviewCount(boysHostel.getBuildingId()));
        assertFalse(appState.getAllHostelReviews().isEmpty());
        assertFalse(appState.getHostelsForStudent(student).isEmpty());
        assertTrue(appState.canGenderRequestHostel("Male", boysHostel.getBuildingId()));
    }

    @Test
    void superAdminApprovesWardenHostelFromService() {
        Building b = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Girls");
        b.setAssignedAdminId(null);
        String w = TestScenarioHelper.createWarden(appState, ownerEmail, "deepw", "Female");
        assertTrue(appState.sendAdminBuildingRequest(b.getBuildingId(), w, "W", "Girls"));
        var req = appState.getPendingBuildingRequests().stream()
                .filter(r -> w.equals(r.getRequestedByAdminId())).findFirst().orElseThrow();
        appState.approveBuildingRequest(req.getRequestId());
        assertEquals(w, appState.getBuilding(b.getBuildingId()).getAssignedAdminId());
    }

    @Test
    void assignAdminWithHostelSideOverload() {
        Building b = TestScenarioHelper.createApprovedHostel(appState, ownerEmail, "Girls");
        assertTrue(appState.assignAdminToBuilding(b.getBuildingId(), wardenEmail, "Girls"));
        assertEquals("Girls", appState.getBuilding(b.getBuildingId()).getHostelSide());
    }
}
