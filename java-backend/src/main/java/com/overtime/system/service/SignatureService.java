package com.overtime.system.service;

import com.overtime.system.entity.Signature;
import com.overtime.system.entity.User;
import com.overtime.system.repository.SignatureRepository;
import com.overtime.system.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class SignatureService {

    private final SignatureRepository signatureRepository;
    private final UserRepository userRepository;

    public SignatureService(SignatureRepository signatureRepository, UserRepository userRepository) {
        this.signatureRepository = signatureRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public Signature saveSignature(String employeeNo, String type, String data, String imageData) {
        User user = userRepository.findByEmployeeNo(employeeNo)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 检查是否已存在该类型的签名
        Optional<Signature> existing = signatureRepository.findByUserAndType(user, type);
        Signature signature;
        if (existing.isPresent()) {
            signature = existing.get();
            signature.setData(data);
            signature.setImageData(imageData);
            signature.setUpdateTime(LocalDateTime.now());
        } else {
            signature = new Signature();
            signature.setUser(user);
            signature.setType(type);
            signature.setData(data);
            signature.setImageData(imageData);
            signature.setCreateTime(LocalDateTime.now());
            signature.setUpdateTime(LocalDateTime.now());
        }

        return signatureRepository.save(signature);
    }

    public Signature getSignature(String employeeNo, String type) {
        User user = userRepository.findByEmployeeNo(employeeNo)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        return signatureRepository.findByUserAndType(user, type)
                .orElseThrow(() -> new RuntimeException("签名不存在"));
    }

    public List<Signature> getSignaturesByUser(String employeeNo) {
        User user = userRepository.findByEmployeeNo(employeeNo)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        return signatureRepository.findByUser(user);
    }
}
