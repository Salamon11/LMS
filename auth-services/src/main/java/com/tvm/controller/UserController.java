package com.tvm.controller;

import com.tvm.model.Role;
import com.tvm.model.UserEntity;
import com.tvm.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/rest")
public class UserController
{
    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping
    public List<UserEntity> getUsers(){
        return userService.getUsers();
    }

    @GetMapping("/{id}")
    public UserEntity getUserById(@PathVariable Long id){
        return userService.getUserById(id);
    }

    @PostMapping
    public UserEntity saveUser(@RequestBody UserEntity user){
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userService.saveUser(user);
    }
    ///register — Only STUDENT Can Register
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody UserEntity user){
        if (!user.getRole().equals(Role.STUDENT)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Only STUDENT role allowed to register");
        }
        if (userService.existsByUsername(user.getUsername())) {
            return ResponseEntity.badRequest().body("Username already exists");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        UserEntity savedUser = userService.saveUser(user);
        return ResponseEntity.ok(savedUser);
    }
    ///admin/create-user for ADMIN only
    @PostMapping("/admin/create-user")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createUser(@RequestBody UserEntity user){
        if (user.getRole() == Role.STUDENT) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Admins can only create INSTRUCTOR or ADMIN roles");
        }
        if (userService.existsByUsername(user.getUsername())) {
            return ResponseEntity.badRequest().body("Username already exists");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        UserEntity savedUser = userService.saveUser(user);
        return ResponseEntity.ok(savedUser);
    }


}
