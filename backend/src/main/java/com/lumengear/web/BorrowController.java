package com.lumengear.web;

import com.lumengear.dto.ApiModels.BorrowDetail;
import com.lumengear.dto.ApiModels.BorrowSummary;
import com.lumengear.dto.ApiModels.CreateBorrowRequest;
import com.lumengear.dto.ApiModels.RejectRequest;
import com.lumengear.service.BorrowQueryService;
import com.lumengear.service.BorrowService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/borrow-requests")
public class BorrowController {

    private final BorrowQueryService query;
    private final BorrowService borrowService;

    public BorrowController(BorrowQueryService query, BorrowService borrowService) {
        this.query = query;
        this.borrowService = borrowService;
    }

    @GetMapping
    public List<BorrowSummary> list() {
        return query.list();
    }

    @GetMapping("/{id}")
    public BorrowDetail get(@PathVariable Long id) {
        return query.get(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('BORROWER')")
    public BorrowDetail create(@Valid @RequestBody CreateBorrowRequest request) {
        return borrowService.create(request);
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('BORROWER')")
    public BorrowDetail cancel(@PathVariable Long id) {
        return borrowService.cancel(id);
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public BorrowDetail approve(@PathVariable Long id) {
        return borrowService.approve(id);
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public BorrowDetail reject(@PathVariable Long id, @Valid @RequestBody RejectRequest request) {
        return borrowService.reject(id, request.reason());
    }
}
