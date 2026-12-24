package com.anaskhaloul.nexusdesk.repository;

import com.anaskhaloul.nexusdesk.domain.Ticket;
import com.anaskhaloul.nexusdesk.domain.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    Optional<Ticket> findTopByOrderByIdDesc();
    Optional<Ticket> findByTicketKey(String ticketKey);
    @Query("select t from Ticket t where (:status is null or t.status = :status) and (:q is null or lower(t.ticketKey) like lower(concat('%', :q, '%')) or lower(t.title) like lower(concat('%', :q, '%')) or lower(t.requester) like lower(concat('%', :q, '%'))) order by t.updatedAt desc")
    List<Ticket> search(@Param("status") TicketStatus status, @Param("q") String q);
    @Query("select t from Ticket t where t.demoSample = true and (:status is null or t.status = :status) and (:q is null or lower(t.ticketKey) like lower(concat('%', :q, '%')) or lower(t.title) like lower(concat('%', :q, '%')) or lower(t.requester) like lower(concat('%', :q, '%'))) order by t.updatedAt desc")
    List<Ticket> searchPublicDemo(@Param("status") TicketStatus status, @Param("q") String q);
    long countByDemoSampleTrue();
    long countByDemoSampleTrueAndStatus(TicketStatus status);
    long countByDemoSampleTrueAndDueAtBeforeAndStatusNotIn(LocalDateTime now, List<TicketStatus> excluded);
    long countByDemoSampleTrueAndCreatedAtAfter(LocalDateTime since);
    List<Ticket> findTop8ByDemoSampleTrueOrderByUpdatedAtDesc();
    long countByStatus(TicketStatus status);
    long countByDueAtBeforeAndStatusNotIn(LocalDateTime now, List<TicketStatus> excluded);
    long countByCreatedAtAfter(LocalDateTime since);
    List<Ticket> findTop8ByOrderByUpdatedAtDesc();
}
