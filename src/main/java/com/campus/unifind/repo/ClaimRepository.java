package com.campus.unifind.repo;
import com.campus.unifind.model.Claim;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ClaimRepository extends JpaRepository<Claim,Long>{ List<Claim> findAllByOrderByCreatedAtDesc(); boolean existsByItem_IdAndClaimantEmailAndStatus(Long itemId,String email,String status); long countByStatus(String status); }
