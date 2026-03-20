package com.voltex.invoice.repository;

import com.voltex.invoice.domain.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, String> {
    Optional<Invoice> findByInstallationIdAndPeriod(String installationId, String period);
    List<Invoice> findByClientIdOrderByDueDateDesc(String clientId);
    List<Invoice> findByClientIdAndStatus(String clientId, Invoice.InvoiceStatus status);
    List<Invoice> findByClientIdAndPeriod(String clientId, String period);

    // For billing-collection-service to find overdue invoices
    @Query("SELECT i FROM Invoice i WHERE i.status IN ('OPEN','OVERDUE') AND i.dueDate < :now")
    List<Invoice> findOverdueInvoices(LocalDateTime now);
}
