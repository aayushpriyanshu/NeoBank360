package com.neobank.service;

import com.neobank.dto.*;
import com.neobank.entity.Bill;
import com.neobank.entity.BillStatus;
import com.neobank.repository.BillRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
public class BillService {
    private final BillRepository billRepository;
    private final CurrentUserService currentUserService;
    private final RewardService rewardService;

    @Value("${app.bill.reminder-days:3}")
    private int reminderDays;

    public BillService(BillRepository billRepository, CurrentUserService currentUserService, RewardService rewardService) {
        this.billRepository = billRepository;
        this.currentUserService = currentUserService;
        this.rewardService = rewardService;
    }

    @Transactional
    public BillResponse create(BillRequest request) {
        var user = currentUserService.getCurrentUser();

        if (!request.dueDate().isAfter(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Due date must be in the future");
        }

        YearMonth ym = YearMonth.from(request.dueDate());
        LocalDate start = ym.atDay(1);
        LocalDate end = ym.atEndOfMonth();

        boolean exists = billRepository.existsByUser_IdAndBillerNameIgnoreCaseAndDueDateBetween(
                user.getId(), request.billerName().trim(), start, end);
        if (exists) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Duplicate biller for the same month");
        }

        Bill bill = new Bill();
        bill.setUser(user);
        bill.setBillerName(request.billerName().trim());
        bill.setAmount(request.amount());
        bill.setDueDate(request.dueDate());
        bill.setStatus(BillStatus.PENDING);

        bill = billRepository.save(bill);
        return toResponse(bill);
    }

    @Transactional
    public BillResponse updateStatus(Long billId, BillStatusUpdateRequest request) {
        Long userId = currentUserService.getCurrentUserId();
        Bill bill = billRepository.findByIdAndUser_Id(billId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Bill not found"));

        BillStatus current = bill.getStatus();
        BillStatus next = request.status();

        // Allowed: PENDING -> PAID or PENDING -> OVERDUE
        if (current != BillStatus.PENDING || (next != BillStatus.PAID && next != BillStatus.OVERDUE)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid status transition");
        }

        bill.setStatus(next);
        bill = billRepository.save(bill);

        if (next == BillStatus.PAID) {
            int points = Math.max(1, bill.getAmount().intValue() / 100); // simple accrual rule
            rewardService.addPoints(userId, points);
        }

        return toResponse(bill);
    }

    @Transactional
    public List<BillResponse> listMine() {
        Long userId = currentUserService.getCurrentUserId();
        return billRepository.findByUser_IdOrderByDueDateAsc(userId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private BillResponse toResponse(Bill bill) {
        boolean remind = bill.getStatus() == BillStatus.PENDING
                && !bill.getDueDate().isBefore(LocalDate.now())
                && !bill.getDueDate().isAfter(LocalDate.now().plusDays(reminderDays));

        return new BillResponse(
                bill.getId(),
                bill.getBillerName(),
                bill.getAmount(),
                bill.getDueDate(),
                bill.getStatus(),
                remind
        );
    }
}