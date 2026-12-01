package com.lumengear.web;

import com.lumengear.domain.GearStatus;
import com.lumengear.dto.ApiModels.GearRequest;
import com.lumengear.dto.ApiModels.GearStatusRequest;
import com.lumengear.dto.ApiModels.GearUpdateRequest;
import com.lumengear.dto.ApiModels.GearView;
import com.lumengear.service.GearService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/gear")
public class GearController {

    private final GearService gearService;

    public GearController(GearService gearService) {
        this.gearService = gearService;
    }

    @GetMapping
    public List<GearView> list(@RequestParam(required = false) String keyword,
                               @RequestParam(required = false) GearStatus status) {
        return gearService.list(keyword, status);
    }

    @GetMapping("/{id}")
    public GearView get(@PathVariable Long id) {
        return gearService.get(id);
    }

    @GetMapping(value = "/{id}/qr.png", produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] qr(@PathVariable Long id) {
        return gearService.qrPng(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public GearView create(@Valid @RequestBody GearRequest request) {
        return gearService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public GearView update(@PathVariable Long id, @Valid @RequestBody GearUpdateRequest request) {
        return gearService.update(id, request);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public GearView changeStatus(@PathVariable Long id, @Valid @RequestBody GearStatusRequest request) {
        return gearService.changeStatus(id, request.status());
    }
}
