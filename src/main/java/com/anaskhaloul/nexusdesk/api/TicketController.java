package com.anaskhaloul.nexusdesk.api;

import com.anaskhaloul.nexusdesk.api.ApiModels.*;
import com.anaskhaloul.nexusdesk.domain.TicketStatus;
import com.anaskhaloul.nexusdesk.service.TicketService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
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
    public TicketController(TicketService service, @Value("${app.demo.read-only:false}") boolean demoReadOnly) { this.service = service; this.demoReadOnly = demoReadOnly; }
    @GetMapping("/config") public Map<String, Boolean> config() { return Collections.singletonMap("readOnly", demoReadOnly); }
    @GetMapping("/dashboard") public DashboardView dashboard() { return service.dashboard(); }
    @GetMapping("/tickets") public List<TicketView> list(@RequestParam(required = false) TicketStatus status, @RequestParam(required = false) String q) { return service.search(status, q); }
    @GetMapping("/tickets/{id}") public TicketView get(@PathVariable Long id) { return service.get(id); }
    @PostMapping("/tickets") public TicketView create(@Valid @RequestBody CreateTicketRequest request) { requireWritable(); return service.create(request); }
    @PatchMapping("/tickets/{id}/status") public TicketView status(@PathVariable Long id, @Valid @RequestBody UpdateStatusRequest request) { requireWritable(); return service.updateStatus(id, request); }
    @PatchMapping("/tickets/{id}/assignment") public TicketView assign(@PathVariable Long id, @Valid @RequestBody AssignRequest request) { requireWritable(); return service.assign(id, request); }
    @PostMapping("/tickets/{id}/activities") public TicketView comment(@PathVariable Long id, @Valid @RequestBody CommentRequest request) { requireWritable(); return service.comment(id, request); }
    private void requireWritable() { if (demoReadOnly) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This public demo is read-only."); }
}
