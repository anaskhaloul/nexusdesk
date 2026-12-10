package com.anaskhaloul.nexusdesk.api;

import com.anaskhaloul.nexusdesk.api.ApiModels.*;
import com.anaskhaloul.nexusdesk.domain.TicketStatus;
import com.anaskhaloul.nexusdesk.service.TicketService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api")
@Validated
public class TicketController {
    private final TicketService service;
    public TicketController(TicketService service) { this.service = service; }
    @GetMapping("/dashboard") public DashboardView dashboard() { return service.dashboard(); }
    @GetMapping("/tickets") public List<TicketView> list(@RequestParam(required = false) TicketStatus status, @RequestParam(required = false) String q) { return service.search(status, q); }
    @GetMapping("/tickets/{id}") public TicketView get(@PathVariable Long id) { return service.get(id); }
    @PostMapping("/tickets") public TicketView create(@Valid @RequestBody CreateTicketRequest request) { return service.create(request); }
    @PatchMapping("/tickets/{id}/status") public TicketView status(@PathVariable Long id, @Valid @RequestBody UpdateStatusRequest request) { return service.updateStatus(id, request); }
    @PatchMapping("/tickets/{id}/assignment") public TicketView assign(@PathVariable Long id, @Valid @RequestBody AssignRequest request) { return service.assign(id, request); }
    @PostMapping("/tickets/{id}/activities") public TicketView comment(@PathVariable Long id, @Valid @RequestBody CommentRequest request) { return service.comment(id, request); }
}
