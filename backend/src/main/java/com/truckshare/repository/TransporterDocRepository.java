package com.truckshare.repository;

import com.truckshare.entity.TransporterDoc;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface TransporterDocRepository extends JpaRepository<TransporterDoc, Long> {
    Optional<TransporterDoc> findByUserId(Long userId);
}
