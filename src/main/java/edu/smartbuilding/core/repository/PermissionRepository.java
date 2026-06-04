package edu.smartbuilding.core.repository;

import edu.smartbuilding.core.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PermissionRepository extends JpaRepository<Permission, Long> {
}