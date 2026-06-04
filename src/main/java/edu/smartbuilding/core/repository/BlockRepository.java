package edu.smartbuilding.core.repository;

import edu.smartbuilding.core.entity.Block;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BlockRepository extends JpaRepository<Block, Long> {
}