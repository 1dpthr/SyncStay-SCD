package com.mycompany.pbl;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BuildingTransferRequestTest {

    @Test
    void statusAndFields() {
        BuildingTransferRequest req = new BuildingTransferRequest("B1", "Block", "admin1", "Admin", "Need hostel", "Boys");
        assertEquals(BuildingTransferRequest.Status.PENDING, req.getStatus());
        assertEquals("B1", req.getBuildingId());
        assertEquals("Boys", req.getRequestedHostelType());
        req.setStatus(BuildingTransferRequest.Status.APPROVED);
        assertEquals(BuildingTransferRequest.Status.APPROVED, req.getStatus());
    }
}
