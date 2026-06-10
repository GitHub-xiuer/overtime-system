package com.overtime.system.controller;

import com.overtime.system.entity.Signature;
import com.overtime.system.service.SignatureService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/signature")
public class SignatureController {

    private final SignatureService signatureService;

    public SignatureController(SignatureService signatureService) {
        this.signatureService = signatureService;
    }

    @PostMapping
    public ResponseEntity<Signature> saveSignature(@RequestParam String type,
                                                     @RequestParam String data,
                                                     @RequestParam(required = false) String imageData,
                                                     @RequestHeader("X-Employee-No") String employeeNo) {
        Signature signature = signatureService.saveSignature(employeeNo, type, data, imageData);
        return ResponseEntity.ok(signature);
    }

    @GetMapping
    public ResponseEntity<Signature> getSignature(@RequestParam String type,
                                                    @RequestHeader("X-Employee-No") String employeeNo) {
        Signature signature = signatureService.getSignature(employeeNo, type);
        return ResponseEntity.ok(signature);
    }

    @GetMapping("/my")
    public ResponseEntity<List<Signature>> getMySignatures(@RequestHeader("X-Employee-No") String employeeNo) {
        List<Signature> list = signatureService.getSignaturesByUser(employeeNo);
        return ResponseEntity.ok(list);
    }
}
