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
     * API: Lấy danh sách tất cả vai trò (Roles) kèm quyền hạn ngắn gọn
     * FIX LỖI: Cấu trúc lại DTO/Map trả về để chặn đứng lỗi vòng lặp vô hạn Jackson JSON
     * Đường dẫn: GET /api/admin/roles
     */
    @GetMapping
    public ResponseEntity<?> getAllRoles() {
        List<Role> roles = roleRepository.findAll();
        
        List<Map<String, Object>> response = roles.stream().map(role -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", role.getId());
            map.put("name", role.getName());
            map.put("description", role.getDescription());
            
            // Lấy danh sách chi tiết các quyền gán cho vai trò này
            List<Map<String, Object>> perms = role.getPermissions().stream().map(p -> {
                Map<String, Object> pMap = new LinkedHashMap<>();
                pMap.put("id", p.getId());
                pMap.put("name", p.getName());
                pMap.put("description", p.getDescription());
                return pMap;
            }).toList();
            
            map.put("permissions", perms);
            return map;
        }).toList();

        return ResponseEntity.ok(response);
    }

    /**
     * API: Tạo mới một Vai trò (Role) trống ban đầu
     * Đường dẫn: POST /api/admin/roles
     */
    @PostMapping
    public ResponseEntity<?> createRole(@RequestBody Role role) {
        try {
            if (roleRepository.existsByName(role.getName())) {
                return ResponseEntity.badRequest().body(Map.of("error", "Vai trò '" + role.getName() + "' đã tồn tại trong hệ thống!"));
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

            // 5. Cấu trúc lại kết quả trả về an toàn
            Map<String, Object> response = new LinkedHashMap<>();
            response.put("message", "Cập nhật quyền hạn cho vai trò '" + updatedRole.getName() + "' thành công!");
            response.put("roleId", updatedRole.getId());
            response.put("roleName", updatedRole.getName());
            response.put("totalPermissions", permissionSet.size());
            
            List<String> assignedPermissionNames = updatedRole.getPermissions().stream()
                    .map(Permission::getName)
                    .toList();
            response.put("currentPermissions", assignedPermissionNames);

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * API TỐI ƯU THÊM: Xóa vai trò (Role) khỏi hệ thống hạ tầng
     * Đường dẫn: DELETE /api/admin/roles/{id}
     */
    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> deleteRole(@PathVariable Long id) {
        try {
            Role role = roleRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy Vai trò với ID: " + id));
            
            // Chặn xóa các vai trò tối cao để tránh sập phân quyền hệ thống
            if ("ADMIN".equalsIgnoreCase(role.getName()) || "MANAGER".equalsIgnoreCase(role.getName())) {
                return ResponseEntity.badRequest().body(Map.of("error", "Không được phép xóa vai trò hệ thống cốt lõi!"));
            }

            roleRepository.delete(role);
            return ResponseEntity.ok(Map.of("message", "Đã xóa thành công vai trò '" + role.getName() + "' khỏi hệ thống!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}