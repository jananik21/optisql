package com.optisql.repository;

import com.optisql.entity.OptimizationJob;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OptimizationJobRepository extends JpaRepository<OptimizationJob, UUID> {

    List<OptimizationJob> findAllByOrderByCreatedAtDesc(Pageable pageable);
}
