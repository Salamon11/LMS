package com.tvm.controller;

import com.tvm.dto.*;
import com.tvm.security.TokenValidator;
import com.tvm.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;

import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/modules")

public class ModuleController {

    @Autowired
    private ModuleService moduleService;

    @Autowired
    private TokenValidator tokenValidator;

    @PostMapping("/{courseId}/modules")
    public ResponseEntity<ModuleDTO> addModule(@PathVariable Long courseId,
                                               @RequestBody ModuleDTO dto,
                                               @RequestHeader("Authorization") String tokenHeader) {
        tokenValidator.validateWithRoles(tokenHeader, Set.of("ROLE_ADMIN", "ROLE_INSTRUCTOR"));
        return ResponseEntity.ok(moduleService.addModuleToCourse(courseId, dto));
    }

    @GetMapping("/{courseId}/modules")
    public ResponseEntity<List<ModuleDTO>> getModules(@PathVariable Long courseId,
                                                      @RequestHeader("Authorization") String tokenHeader) {
        tokenValidator.validateWithRoles(tokenHeader, Set.of("ROLE_ADMIN", "ROLE_INSTRUCTOR"));
        return ResponseEntity.ok(moduleService.getModulesByCourse(courseId));
    }

//    @GetMapping
//    public ResponseEntity<List<ModuleResponseDTO>> getModules(@PathVariable Long courseId) {
//        List<ModuleResponseDTO> modules = moduleService.getModulesByCourse(courseId);
//        return ResponseEntity.ok(modules);
//    }
    @PutMapping("/{id}")
    public ResponseEntity<ModuleDTO> updateModule(@PathVariable Long id,
                                                  @RequestBody ModuleDTO dto,
                                                  @RequestHeader("Authorization") String tokenHeader) {
        tokenValidator.validateWithRoles(tokenHeader, Set.of("ROLE_ADMIN", "ROLE_INSTRUCTOR"));
        return ResponseEntity.ok(moduleService.updateModule(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteModule(@PathVariable Long id,
                                             @RequestHeader("Authorization") String tokenHeader) {
        tokenValidator.validateWithRoles(tokenHeader, Set.of("ROLE_ADMIN", "ROLE_INSTRUCTOR"));
        moduleService.deleteModule(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{courseId}")
    public ResponseEntity<ModuleDTO> createModule(
            @PathVariable Long courseId,
            @RequestBody ModuleDTO dto,
            @RequestHeader("Authorization") String tokenHeader
    ) {
        tokenValidator.validateWithRoles(tokenHeader, Set.of("ROLE_ADMIN", "ROLE_INSTRUCTOR"));
        ModuleDTO created = moduleService.addModuleToCourse(courseId, dto);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }
    // ModuleController.java

    @GetMapping("/single/{id}")

    public ResponseEntity<ModuleDTO> getModuleById(@PathVariable Long id) {
        return ResponseEntity.ok(moduleService.getModuleById(id));
    }


}
