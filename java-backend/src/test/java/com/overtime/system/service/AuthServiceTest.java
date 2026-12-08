package com.overtime.system.service;

import com.overtime.system.common.BusinessException;
import com.overtime.system.common.ErrorCode;
import com.overtime.system.dto.LoginRequest;
import com.overtime.system.dto.LoginResponse;
import com.overtime.system.entity.User;
import com.overtime.system.repository.UserRepository;
import com.overtime.system.security.JwtTokenProvider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private AuthService authService;

    private User alice() {
        User user = new User();
        user.setId(1L);
        user.setEmployeeNo("EMP001");
        user.setName("张三");
        user.setPassword("$2a$10$encoded");
        user.setRole(User.Role.EMPLOYEE);
        return user;
    }

    private LoginRequest loginRequest(String password) {
        LoginRequest request = new LoginRequest();
        request.setEmployeeNo("EMP001");
        request.setPassword(password);
        return request;
    }

    @Test
    @DisplayName("账号密码正确时返回令牌与用户信息")
    void shouldLoginWithCorrectPassword() {
        when(userRepository.findByEmployeeNo("EMP001")).thenReturn(Optional.of(alice()));
        when(passwordEncoder.matches("***REMOVED***", "$2a$10$encoded")).thenReturn(true);
        when(jwtTokenProvider.generateToken("EMP001", "EMPLOYEE")).thenReturn("signed-token");

        LoginResponse response = authService.login(loginRequest("***REMOVED***"));

        assertEquals("signed-token", response.getToken());
        assertEquals("EMP001", response.getUser().getEmployeeNo());
    }

    @Test
    @DisplayName("密码错误抛出业务异常而不是 500")
    void shouldRejectWrongPasswordWithBusinessError() {
        when(userRepository.findByEmployeeNo("EMP001")).thenReturn(Optional.of(alice()));
        when(passwordEncoder.matches("wrong", "$2a$10$encoded")).thenReturn(false);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> authService.login(loginRequest("wrong")));
        assertEquals(ErrorCode.PASSWORD_ERROR, exception.getErrorCode());
        verify(jwtTokenProvider, never()).generateToken(anyString(), anyString());
    }

    @Test
    @DisplayName("账号不存在时提示与密码错误一致，避免工号被枚举")
    void shouldNotRevealWhetherEmployeeExists() {
        when(userRepository.findByEmployeeNo("EMP001")).thenReturn(Optional.empty());

        BusinessException exception = assertThrows(BusinessException.class,
                () -> authService.login(loginRequest("***REMOVED***")));
        assertEquals(ErrorCode.PASSWORD_ERROR, exception.getErrorCode());
        verify(passwordEncoder, never()).matches(anyString(), any());
    }
}
