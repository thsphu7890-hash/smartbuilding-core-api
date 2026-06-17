package edu.smartbuilding.core.controller;

import edu.smartbuilding.core.entity.Role;
import edu.smartbuilding.core.entity.Permission;
import edu.smartbuilding.core.repository.PermissionRepository;
import edu.smartbuilding.core.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.LinkedHashMap;

@RestController
@RequestMapping("/api/admin/roles")
@CrossOrigin(origins = "*")
public class RoleController {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    /**
     * API: Lấy danh sách tất cả vai trò (Roles) kèm theo các quyền hiện tại của vai trò đó
     * Đường dẫn: GET /api/admin/roles
     */
    @GetMapping
    public ResponseEntity<?> getAllRoles() {
        return ResponseEntity.ok(roleRepository.findAll());
    }

    /**
     * API: Tạo mới một Vai trò (Role) trống ban đầu
     * Đường dẫn: POST /api/admin/roles
     */
    @PostMapping
    public ResponseEntity<?> createRole(@RequestBody Role role) {
        try {
            if (roleRepository.existsByName(role.getName())) {
                return ResponseEntity.badRequest().body(Map.of("error", "Vai trò này đã tồn tại!"));
            }
            Role saved = roleRepository.save(role);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * API: Tạo mới một Quyền hạn (Permission) vào danh mục hệ thống
     * Đường dẫn: POST /api/admin/roles/permissions
     */
    @PostMapping("/permissions")
    public ResponseEntity<?> createPermission(@RequestBody Permission permission) {
        try {
            Permission saved = permissionRepository.save(permission);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * API: Lấy toàn bộ danh mục quyền hạn (Permissions) có trong hệ thống để hiển thị lên form cấu hình
     * Đường dẫn: GET /api/admin/roles/permissions
     */
    @GetMapping("/permissions")
    public ResponseEntity<?> getAllPermissions() {
        return ResponseEntity.ok(permissionRepository.findAll());
    }

    /**
     * API: Cập nhật hoặc gán danh sách quyền (Permissions) mới cho một Vai trò (Role)
     * Đường dẫn: PUT /api/admin/roles/{roleId}/permissions
     */
    @PutMapping("/{roleId}/permissions")
    @Transactional
    public ResponseEntity<?> updateRolePermissions(
            @PathVariable Long roleId, 
            @RequestBody Map<String, List<Long>> body) {
        try {
            // 1. Tìm Role cần cấu hình
            Role role = roleRepository.findById(roleId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy Vai trò với ID: " + roleId));

            // 2. Lấy danh sách ID quyền được gửi lên từ Request Body
            List<Long> permissionIds = body.get("permissionIds");
            if (permissionIds == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Danh sách permissionIds không được để trống!"));
            }

            // 3. Tìm các Permission tương ứng trong DB và chuyển về dạng Set
            List<Permission> permissions = permissionRepository.findAllById(permissionIds);
            Set<Permission> permissionSet = new HashSet<>(permissions);

            // 4. Gán Set quyền mới vào Role và lưu lại
            role.setPermissions(permissionSet);
            Role updatedRole = roleRepository.save(role);

            // 5. Thay vì trả về trả trực tiếp entity gây lỗi vòng lặp Jackson, ta cấu trúc lại kết quả trả về
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("message", "Cập nhật quyền hạn cho vai trò '" + updatedRole.getName() + "' thành công!");
            response.put("roleId", updatedRole.getId());
            response.put("roleName", updatedRole.getName());
            response.put("totalPermissions", permissionSet.size());
            
            // Trích xuất danh sách tên quyền ngắn gọn để hiển thị trực quan lên Postman
            List<String> assignedPermissionNames = updatedRole.getPermissions().stream()
                    .map(Permission::getName)
                    .toList();
            response.put("currentPermissions", assignedPermissionNames);

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}