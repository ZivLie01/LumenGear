package com.lumengear.web;

import com.lumengear.dto.ApiModels.BorrowDetail;
import com.lumengear.dto.ApiModels.OperationPreview;
import com.lumengear.dto.ApiModels.PayloadRequest;
import com.lumengear.dto.ApiModels.ReturnRequest;
import com.lumengear.service.ReturnService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/returns")
@PreAuthorize("hasAnyRole('STAFF','ADMIN')")
public class ReturnController {

    private final ReturnService returnService;

    public ReturnController(ReturnService returnService) {
        this.returnService = returnService;
    }

    @PostMapping("/preview")
    public OperationPreview preview(@Valid @RequestBody PayloadRequest request) {
        return returnService.preview(request.payload());
    }

    @PostMapping
    public BorrowDetail returnGear(@Valid @RequestBody ReturnRequest request) {
        return returnService.returnGear(request);
    }
}
