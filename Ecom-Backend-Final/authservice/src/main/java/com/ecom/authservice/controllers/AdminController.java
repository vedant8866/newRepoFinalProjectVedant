package com.ecom.authservice.controllers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import com.ecom.authservice.models.Admin;
import com.ecom.authservice.repositories.AdminRepository;

@RestController
public class AdminController {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // POST /admin-login
    @PostMapping("/admin-login")
    public ResponseEntity<?> adminLogin(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");

        Optional<Admin> adminOpt = adminRepository.findByUsername(username);
        if (adminOpt.isPresent()) {
            Admin admin = adminOpt.get();
            if (!"ACTIVE".equals(admin.getStatus())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("error", "Admin account is inactive"));
            }
            if (passwordEncoder.matches(password, admin.getPassword())) {
                Map<String, String> response = new HashMap<>();
                response.put("username", admin.getUsername());
                response.put("email", admin.getEmail());
                return ResponseEntity.ok(response);
            }
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Invalid admin credentials"));
    }

    // POST /admin/create
    @PostMapping("/admin/create")
    public ResponseEntity<?> createAdmin(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");
        String email = request.get("email");

        if (adminRepository.findByUsername(username).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Admin username already exists"));
        }

        Admin admin = new Admin(username, passwordEncoder.encode(password), email);
        adminRepository.save(admin);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Admin created successfully");
        response.put("username", admin.getUsername());
        return ResponseEntity.ok(response);
    }

    // GET /admin/{username}
    @GetMapping("/admin/{username}")
    public ResponseEntity<?> getAdmin(@PathVariable String username) {
        Optional<Admin> adminOpt = adminRepository.findByUsername(username);
        if (adminOpt.isPresent()) {
            Admin admin = adminOpt.get();
            Map<String, Object> response = new HashMap<>();
            response.put("id", admin.getId());
            response.put("username", admin.getUsername());
            response.put("email", admin.getEmail());
            response.put("status", admin.getStatus());
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.notFound().build();
    }

    // GET /admin/list
    @GetMapping("/admin/list")
    public ResponseEntity<?> getAllAdmins() {
        List<Admin> admins = adminRepository.findAll();
        List<Map<String, Object>> response = admins.stream().map(admin -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", admin.getId());
            map.put("username", admin.getUsername());
            map.put("email", admin.getEmail());
            map.put("status", admin.getStatus());
            return map;
        }).toList();
        return ResponseEntity.ok(response);
    }

    // PUT /admin/{username}/status
    @PutMapping("/admin/{username}/status")
    public ResponseEntity<?> updateAdminStatus(@PathVariable String username, @RequestParam String status) {
        Optional<Admin> adminOpt = adminRepository.findByUsername(username);
        if (adminOpt.isPresent()) {
            Admin admin = adminOpt.get();
            admin.setStatus(status);
            adminRepository.save(admin);
            return ResponseEntity.ok(Map.of("message", "Admin status updated to " + status));
        }
        return ResponseEntity.notFound().build();
    }

    // PUT /admin/{username}/password
    @PutMapping("/admin/{username}/password")
    public ResponseEntity<?> updateAdminPassword(@PathVariable String username, @RequestBody Map<String, String> request) {
        String currentPassword = request.get("currentPassword");
        String newPassword = request.get("newPassword");

        Optional<Admin> adminOpt = adminRepository.findByUsername(username);
        if (adminOpt.isPresent()) {
            Admin admin = adminOpt.get();
            if (!passwordEncoder.matches(currentPassword, admin.getPassword())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Current password is incorrect"));
            }
            admin.setPassword(passwordEncoder.encode(newPassword));
            adminRepository.save(admin);
            return ResponseEntity.ok(Map.of("message", "Password updated successfully"));
        }
        return ResponseEntity.notFound().build();
    }

    // DELETE /admin/{username}
    @DeleteMapping("/admin/{username}")
    public ResponseEntity<?> deleteAdmin(@PathVariable String username) {
        Optional<Admin> adminOpt = adminRepository.findByUsername(username);
        if (adminOpt.isPresent()) {
            adminRepository.delete(adminOpt.get());
            return ResponseEntity.ok(Map.of("message", "Admin deleted successfully"));
        }
        return ResponseEntity.notFound().build();
    }
}
