package com.sch.sasing.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
public class AuthController {

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        String username = credentials.get("username");
        String password = credentials.get("password");

        // بيانات تجريبية مؤقتة (يمكنك لاحقاً ربطها بقاعدة البيانات ومطابقة كلمة المرور)
        if ("admin".equals(username) && "TZ1234567**".equals(password)) {
            return ResponseEntity.ok(Map.of("message", "تم تسجيل الدخول بنجاح", "username", username));
        } else {
            return ResponseEntity.status(401).body(Map.of("error", "اسم المستخدم أو كلمة المرور غير صحيحة"));
        }
    }
}