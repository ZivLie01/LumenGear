package com.lumengear.web;

import com.lumengear.dto.ApiModels.BorrowDetail;
import com.lumengear.dto.ApiModels.CheckoutRequest;
import com.lumengear.dto.ApiModels.OperationPreview;
import com.lumengear.dto.ApiModels.PayloadRequest;
import com.lumengear.service.CheckoutService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/checkout")
@PreAuthorize("hasAnyRole('STAFF','ADMIN')")
public class CheckoutController {

    private final CheckoutService checkoutService;

    public CheckoutController(CheckoutService checkoutService) {
        this.checkoutService = checkoutService;
    }

    @PostMapping("/preview")
    public OperationPreview preview(@Valid @RequestBody PayloadRequest request) {
        return checkoutService.preview(request.payload());
    }

    @PostMapping
    public BorrowDetail checkout(@Valid @RequestBody CheckoutRequest request) {
        return checkoutService.checkout(request);
    }
}
