package com.anaskhaloul.nexusdesk.api;

import com.anaskhaloul.nexusdesk.api.ApiModels.*;
import com.anaskhaloul.nexusdesk.domain.TicketStatus;
import com.anaskhaloul.nexusdesk.service.TicketService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import javax.validation.Valid;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@Validated
public class TicketController {
    private final TicketService service;
    private final boolean demoReadOnly;
    private final boolean publicSubmissions;
    public TicketController(TicketService service, @Value("${app.demo.read-only:false}") boolean demoReadOnly,
            @Value("${app.demo.public-submissions:true}") boolean publicSubmissions) {
        this.service = service; this.demoReadOnly = demoReadOnly; this.publicSubmissions = publicSubmissions;
    }
    @GetMapping("/config") public Map<String, Boolean> config() {
        java.util.Map<String, Boolean> result = new java.util.LinkedHashMap<>();
        result.put("readOnly", demoReadOnly); result.put("publicSubmissions", publicSubmissions); return result;
    }
    @GetMapping("/staff/check") public Map<String, Boolean> staffCheck() { return Collections.singletonMap("authenticated", true); }
    @GetMapping("/dashboard") public DashboardView dashboard() {
        DashboardView view = isStaff() ? service.dashboard() : service.publicDemoDashboard();
        if (!isStaff()) view.recent.forEach(this::hideEmail); return view;
    }
    @GetMapping("/tickets") public List<TicketView> list(@RequestParam(required = false) TicketStatus status, @RequestParam(required = false) String q) {
        List<TicketView> result = isStaff() ? service.search(status, q) : service.publicDemoSearch(status, q);
        if (!isStaff()) result.forEach(this::hideEmail); return result;
    }
    @GetMapping("/tickets/{id}") public TicketView get(@PathVariable Long id) { return service.get(id); }
    @PostMapping("/tickets") public TicketView create(@Valid @RequestBody CreateTicketRequest request) {
        requireWritable(); if (!publicSubmissions) requireStaff(); TicketView result = service.create(request);
        if (!isStaff()) { hideEmail(result); result.title = null; result.priority = null; result.dueAt = null; }
        return result;
    }
    @PatchMapping("/tickets/{id}/status") public TicketView status(@PathVariable Long id, @Valid @RequestBody UpdateStatusRequest request) {
        requireWritable(); request.actor = staffActor(); return service.updateStatus(id, request);
    }
    @PatchMapping("/tickets/{id}/assignment") public TicketView assign(@PathVariable Long id, @Valid @RequestBody AssignRequest request) {
        requireWritable(); request.actor = staffActor(); return service.assign(id, request);
    }
    @PostMapping("/tickets/{id}/activities") public TicketView comment(@PathVariable Long id, @Valid @RequestBody CommentRequest request) {
        requireWritable(); request.actor = staffActor(); return service.comment(id, request);
    }
    private void requireWritable() { if (demoReadOnly) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This public demo is read-only."); }
    private boolean isStaff() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken);
    }
    private void requireStaff() { if (!isStaff()) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Staff sign-in required."); }
    private String staffActor() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken)
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Staff sign-in required.");
        return auth.getName();
    }
    private void hideEmail(TicketView view) {
        view.requesterEmail = null; view.description = null;
        view.activities = null;
    }
}
