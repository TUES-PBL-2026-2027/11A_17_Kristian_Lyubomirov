package com.lynk.backend.repository;
import com.lynk.backend.model.Report;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface ReportRepository extends JpaRepository<Report, UUID> {}
