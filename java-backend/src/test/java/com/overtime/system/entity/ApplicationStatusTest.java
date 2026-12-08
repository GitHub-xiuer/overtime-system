package com.overtime.system.entity;

import com.overtime.system.common.BusinessException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApplicationStatusTest {

    @Test
    @DisplayName("草稿可保存为草稿或提交审批")
    void draftCanBeSavedOrSubmitted() {
        assertTrue(ApplicationStatus.DRAFT.canTransitTo(ApplicationStatus.DRAFT));
        assertTrue(ApplicationStatus.DRAFT.canTransitTo(ApplicationStatus.PENDING));
    }

    @Test
    @DisplayName("草稿不允许直接被置为通过或驳回")
    void draftCannotJumpToFinal() {
        assertFalse(ApplicationStatus.DRAFT.canTransitTo(ApplicationStatus.APPROVED));
        assertFalse(ApplicationStatus.DRAFT.canTransitTo(ApplicationStatus.REJECTED));
        assertThrows(BusinessException.class,
                () -> ApplicationStatus.DRAFT.transitTo(ApplicationStatus.APPROVED));
    }

    @Test
    @DisplayName("待审批可被通过或驳回")
    void pendingCanBeDecided() {
        assertEquals(ApplicationStatus.APPROVED,
                ApplicationStatus.PENDING.transitTo(ApplicationStatus.APPROVED));
        assertEquals(ApplicationStatus.REJECTED,
                ApplicationStatus.PENDING.transitTo(ApplicationStatus.REJECTED));
    }

    @Test
    @DisplayName("终态不可再流转")
    void finalStatusIsTerminal() {
        assertTrue(ApplicationStatus.APPROVED.isFinal());
        assertTrue(ApplicationStatus.REJECTED.isFinal());
        assertFalse(ApplicationStatus.PENDING.isFinal());
        assertThrows(BusinessException.class,
                () -> ApplicationStatus.APPROVED.transitTo(ApplicationStatus.PENDING));
    }

    @Test
    @DisplayName("提交时只允许草稿与待审批")
    void onlyDraftAndPendingAreSubmittable() {
        assertTrue(ApplicationStatus.isSubmittable(ApplicationStatus.DRAFT));
        assertTrue(ApplicationStatus.isSubmittable(ApplicationStatus.PENDING));
        assertFalse(ApplicationStatus.isSubmittable(ApplicationStatus.APPROVED));
        assertFalse(ApplicationStatus.isSubmittable(ApplicationStatus.REJECTED));
    }
}
