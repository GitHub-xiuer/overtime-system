package com.overtime.system.controller;

import com.overtime.system.common.ApiResponse;
import com.overtime.system.dto.SignatureDTO;
import com.overtime.system.security.SecurityUtils;
import com.overtime.system.service.SignatureService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 个人签名留存。签名归属用户取自登录态，不再由请求头声明。
 */
@RestController
@RequestMapping("/api/signature")
public class SignatureController {

    private final SignatureService signatureService;

    public SignatureController(SignatureService signatureService) {
        this.signatureService = signatureService;
    }

    @PostMapping
    public ApiResponse<SignatureDTO> saveSignature(@RequestParam String type,
                                                    @RequestParam String data,
                                                    @RequestParam(required = false) String imageData) {
        return ApiResponse.ok(signatureService.saveSignature(SecurityUtils.currentUser(), type, data, imageData));
    }

    @GetMapping
    public ApiResponse<SignatureDTO> getSignature(@RequestParam String type) {
        return ApiResponse.ok(signatureService.getSignature(SecurityUtils.currentUser(), type));
    }

    @GetMapping("/my")
    public ApiResponse<List<SignatureDTO>> getMySignatures() {
        return ApiResponse.ok(signatureService.getSignaturesByUser(SecurityUtils.currentUser()));
    }
}
