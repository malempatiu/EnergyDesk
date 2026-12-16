package com.server.energydesk.networkpoint.repo;

import com.server.energydesk.networkpoint.entity.NetworkPoint;
import org.jspecify.annotations.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface NetworkPointRepository extends JpaRepository<NetworkPoint, UUID> {
    @EntityGraph(attributePaths = {"operator"})
    @Query("SELECT np FROM NetworkPoint np")
    @NonNull
    Page<NetworkPoint> findAllWithOperator(@NonNull Pageable pageable);

    Page<NetworkPoint> findAllByOperatorId(@NonNull Pageable pageable, UUID operatorId);
}
