package com.overtime.system.repository;

import com.overtime.system.entity.Signature;
import com.overtime.system.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface SignatureRepository extends JpaRepository<Signature, Long> {
    Optional<Signature> findByUserAndType(User user, String type);
    List<Signature> findByUser(User user);
}
