package com.neobank.repository;

import com.neobank.entity.Bill;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BillRepository extends JpaRepository<Bill, Long> {
    boolean existsByUser_IdAndBillerNameIgnoreCaseAndDueDateBetween(
            Long userId, String billerName, LocalDate start, LocalDate end);

    Optional<Bill> findByIdAndUser_Id(Long id, Long userId);

    List<Bill> findByUser_IdOrderByDueDateAsc(Long userId);
}