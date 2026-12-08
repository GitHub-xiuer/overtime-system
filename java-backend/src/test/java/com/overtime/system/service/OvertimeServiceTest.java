package com.overtime.system.service;

import com.overtime.system.common.BusinessException;
import com.overtime.system.dto.ApproveRequest;
import com.overtime.system.dto.OvertimeCreateRequest;
import com.overtime.system.entity.ApplicationStatus;
import com.overtime.system.entity.OvertimeApplication;
import com.overtime.system.entity.User;
import com.overtime.system.repository.OvertimeApplicationRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OvertimeServiceTest {

    @Mock
    private OvertimeApplicationRepository overtimeRepository;

    @Mock
    private ApprovalService approvalService;

    @InjectMocks
    private OvertimeService overtimeService;

    private User user(Long id, String employeeNo) {
        User user = new User();
        user.setId(id);
        user.setEmployeeNo(employeeNo);
        user.setName("测试用户" + id);
        return user;
    }

    private OvertimeCreateRequest request(ApplicationStatus status) {
        OvertimeCreateRequest request = new OvertimeCreateRequest();
        request.setApplyDate(LocalDate.of(2026, 12, 1));
        request.setOvertimeType(OvertimeApplication.OvertimeType.WORKDAY);
        request.setStartTime("2026-12-01T09:00:00");
        request.setEndTime("2026-12-01T11:20:00");
        request.setReason("版本上线");
        request.setStatus(status);
        return request;
    }

    @Test
    @DisplayName("创建时由服务端重算工时并规范化时间")
    void shouldComputeHoursOnCreate() {
        User applicant = user(1L, "EMP001");
        when(overtimeRepository.save(any(OvertimeApplication.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var result = overtimeService.createOvertime(request(ApplicationStatus.PENDING), applicant);

        assertEquals(2.5, result.getHours());
        assertEquals(2.5, result.getActualHours());
        assertEquals("2026-12-01T09:00:00", result.getStartTime());
        assertEquals(LocalDate.of(2026, 12, 1), result.getOvertimeDate());
        assertEquals("PENDING", result.getStatus());
    }

    @Test
    @DisplayName("客户端不允许直接把单据提交为已通过")
    void shouldRejectClientSuppliedApprovedStatus() {
        User applicant = user(1L, "EMP001");

        assertThrows(BusinessException.class,
                () -> overtimeService.createOvertime(request(ApplicationStatus.APPROVED), applicant));
        verify(overtimeRepository, never()).save(any());
    }

    @Test
    @DisplayName("不允许审批自己提交的申请")
    void shouldRejectSelfApproval() {
        User applicant = user(1L, "EMP001");
        OvertimeApplication application = new OvertimeApplication();
        application.setId(10L);
        application.setApplicant(applicant);
        application.setStatus(ApplicationStatus.PENDING);
        when(overtimeRepository.findById(10L)).thenReturn(Optional.of(application));

        ApproveRequest approveRequest = new ApproveRequest();
        approveRequest.setStatus(ApplicationStatus.APPROVED);

        assertThrows(BusinessException.class,
                () -> overtimeService.approveOvertime(10L, approveRequest, applicant));
        verify(overtimeRepository, never()).save(any());
    }

    @Test
    @DisplayName("非草稿状态的申请不允许修改")
    void shouldRejectUpdateWhenNotDraft() {
        User applicant = user(1L, "EMP001");
        OvertimeApplication application = new OvertimeApplication();
        application.setId(10L);
        application.setApplicant(applicant);
        application.setStatus(ApplicationStatus.PENDING);
        when(overtimeRepository.findById(10L)).thenReturn(Optional.of(application));

        assertThrows(BusinessException.class,
                () -> overtimeService.updateOvertime(10L, request(ApplicationStatus.DRAFT), applicant));
    }

    @Test
    @DisplayName("非本人且非管理角色不允许查看单据")
    void shouldRejectViewByOtherEmployee() {
        User applicant = user(1L, "EMP001");
        User other = user(2L, "EMP002");
        other.setRole(User.Role.EMPLOYEE);

        OvertimeApplication application = new OvertimeApplication();
        application.setId(10L);
        application.setApplicant(applicant);
        when(overtimeRepository.findById(10L)).thenReturn(Optional.of(application));

        assertThrows(BusinessException.class,
                () -> overtimeService.getOvertimeById(10L, other));
    }
}
