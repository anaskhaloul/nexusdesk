package com.anaskhaloul.nexusdesk.repository;

import com.anaskhaloul.nexusdesk.domain.TicketActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ActivityRepository extends JpaRepository<TicketActivity, Long> {
    List<TicketActivity> findByTicketIdOrderByCreatedAtDesc(Long ticketId);
}
