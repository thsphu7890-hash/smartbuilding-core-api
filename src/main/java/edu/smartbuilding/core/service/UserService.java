package edu.smartbuilding.core.service;

import edu.smartbuilding.core.entity.User;
import edu.smartbuilding.core.entity.Role;
import edu.smartbuilding.core.entity.ResidentProfile;
import edu.smartbuilding.core.repository.UserRepository;
import edu.smartbuilding.core.repository.RoleRepository;
import edu.smartbuilding.core.repository.ResidentProfileRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Map;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private ResidentProfileRepository residentProfileRepository;

    public User login(Map<String, Object> body) {
        String username = (String) body.get("username");
        String password = (String) body.get("password");

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Tài khoản không tồn tại!"));

        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("Mật khẩu không chính xác!");
        }
        if ("LOCKED".equals(user.getStatus())) {
            throw new RuntimeException("Tài khoản của bạn đã bị khóa!");
        }
        return user;
    }

    @Transactional
    public User createResidentAccount(Long residentId, Map<String, Object> body) {
        ResidentProfile profile = residentProfileRepository.findById(residentId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ cư dân!"));

        if (profile.getUser() != null) {
            throw new RuntimeException("Cư dân này đã được cấp tài khoản!");
        }

        Role residentRole = roleRepository.findByName("ROLE_RESIDENT")
                .orElseThrow(() -> new RuntimeException("Vai trò cư dân chưa khởi tạo!"));

        User user = new User();
        user.setUsername((String) body.get("username"));
        user.setPassword((String) body.get("password"));
        user.setStatus("ACTIVE");
        user.setRole(residentRole);
        User savedUser = userRepository.save(user);

        profile.setUser(savedUser);
        residentProfileRepository.save(profile);

        return savedUser;
    }
}