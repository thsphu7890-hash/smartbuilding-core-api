package edu.smartbuilding.core.service;

import edu.smartbuilding.core.entity.Block;
import edu.smartbuilding.core.repository.BlockRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

@Service
public class BlockService {

    @Autowired
    private BlockRepository blockRepository;

    public List<Block> getAll() {
        return blockRepository.findAll();
    }

    public Block create(Map<String, Object> body) {
        Block block = new Block();
        block.setName((String) body.get("name"));
        block.setServicePrice(Double.valueOf(body.get("servicePrice").toString()));
        block.setTotalFloors(Integer.valueOf(body.get("totalFloors").toString()));
        return blockRepository.save(block);
    }
}