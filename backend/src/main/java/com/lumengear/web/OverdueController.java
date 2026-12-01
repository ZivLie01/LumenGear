package com.lumengear.web;

import com.lumengear.dto.ApiModels.ReminderView;
import com.lumengear.dto.ApiModels.ScanResult;
import com.lumengear.service.OverdueService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/overdue-reminders")
public class OverdueController {

    private final OverdueService overdueService;

    public OverdueController(OverdueService overdueService) {
        this.overdueService = overdueService;
    }

    @GetMapping
    public List<ReminderView> list() {
        return overdueService.list();
    }

    @PostMapping("/scan")
    @PreAuthorize("hasAnyRole('STAFF','ADMIN')")
    public ScanResult scan() {
        return new ScanResult(overdueService.scan());
    }

    @PostMapping("/{id}/acknowledge")
    public ReminderView acknowledge(@PathVariable Long id) {
        return overdueService.acknowledge(id);
    }
}
