package com.lumengear.web;

import com.lumengear.dto.ApiModels.CreateDamageRequest;
import com.lumengear.dto.ApiModels.DamageView;
import com.lumengear.service.DamageService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/damage-records")
@PreAuthorize("hasAnyRole('STAFF','ADMIN')")
public class DamageController {

    private final DamageService damageService;

    public DamageController(DamageService damageService) {
        this.damageService = damageService;
    }

    @GetMapping
    public List<DamageView> list() {
        return damageService.list();
    }

    @PostMapping
    public DamageView create(@Valid @RequestBody CreateDamageRequest request) {
        return damageService.create(request);
    }
}
