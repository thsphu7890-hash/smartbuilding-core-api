package edu.smartbuilding.core.repository;

import edu.smartbuilding.core.entity.Block;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface BlockRepository extends JpaRepository<Block, Long> {
    
    // Đổi thành hàm này để tìm Block có tên KẾT THÚC bằng chữ cái mong muốn
    Optional<Block> findByNameEndsWith(String suffix);
}