package com.overtime.system.service;

import com.overtime.system.common.BusinessException;
import com.overtime.system.common.ErrorCode;
import com.overtime.system.dto.SignatureDTO;
import com.overtime.system.entity.Signature;
import com.overtime.system.entity.User;
import com.overtime.system.repository.SignatureRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 个人签名留存。
 *
 * <p>说明：当前前端把签名直接随审批提交（存于单据 signature 字段），本模块尚未被页面调用，
 * 保留为「常用签名复用」的预留能力；接口已加鉴权并改为 DTO 输出。
 */
@Service
public class SignatureService {

    private final SignatureRepository signatureRepository;

    public SignatureService(SignatureRepository signatureRepository) {
        this.signatureRepository = signatureRepository;
    }

    @Transactional
    public SignatureDTO saveSignature(User user, String type, String data, String imageData) {
        Signature signature = signatureRepository.findByUserAndType(user, type)
                .orElseGet(() -> {
                    Signature created = new Signature();
                    created.setUser(user);
                    created.setType(type);
                    return created;
                });
        signature.setData(data);
        signature.setImageData(imageData);
        return convertToDTO(signatureRepository.save(signature));
    }

    @Transactional(readOnly = true)
    public SignatureDTO getSignature(User user, String type) {
        return signatureRepository.findByUserAndType(user, type)
                .map(this::convertToDTO)
                .orElseThrow(() -> new BusinessException(ErrorCode.SIGNATURE_NOT_FOUND));
    }

    @Transactional(readOnly = true)
    public List<SignatureDTO> getSignaturesByUser(User user) {
        return signatureRepository.findByUser(user).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private SignatureDTO convertToDTO(Signature signature) {
        SignatureDTO dto = new SignatureDTO();
        dto.setId(signature.getId());
        dto.setType(signature.getType());
        dto.setData(signature.getData());
        dto.setImageData(signature.getImageData());
        dto.setSignature(signature.getSignature());
        dto.setUpdateTime(signature.getUpdateTime());
        if (signature.getUser() != null) {
            dto.setEmployeeNo(signature.getUser().getEmployeeNo());
        }
        return dto;
    }
}
