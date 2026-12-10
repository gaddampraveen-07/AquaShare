package com.aquashare.service;

import com.aquashare.entity.*;
import com.aquashare.enums.ExpenseCategory;
import com.aquashare.enums.PaymentStatus;
import com.aquashare.exception.ResourceNotFoundException;
import com.aquashare.repository.*;
import com.aquashare.security.SecurityUtils;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Service
public class ExpenseService {

    public record CreateExpenseRequest(
            @NotNull Long apartmentId,
            @NotNull ExpenseCategory category,
            @NotBlank String description,
            @NotNull @DecimalMin("1.00") BigDecimal amount,
            String paymentMethod,
            PaymentStatus paymentStatus,
            Instant expenseDate
    ) {}

    public record ExpenseDto(
            Long id,
            String expenseCode,
            Long apartmentId,
            String apartmentName,
            Long bookingId,
            ExpenseCategory category,
            String description,
            BigDecimal amount,
            String paymentMethod,
            PaymentStatus paymentStatus,
            String transactionReference,
            Instant expenseDate
    ) {}

    private final ExpenseRepository expenseRepository;
    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;
    private final AccessControlService accessControlService;
    private final PaymentGateway paymentGateway;
    private final SecurityUtils securityUtils;

    public ExpenseService(ExpenseRepository expenseRepository,
                          PaymentRepository paymentRepository,
                          UserRepository userRepository,
                          AccessControlService accessControlService,
                          PaymentGateway paymentGateway,
                          SecurityUtils securityUtils) {
        this.expenseRepository = expenseRepository;
        this.paymentRepository = paymentRepository;
        this.userRepository = userRepository;
        this.accessControlService = accessControlService;
        this.paymentGateway = paymentGateway;
        this.securityUtils = securityUtils;
    }

    @Transactional(readOnly = true)
    public Page<ExpenseDto> getExpenses(Long apartmentId, Pageable pageable) {
        accessControlService.requireApartmentMemberOrAdmin(apartmentId);
        return expenseRepository.findByApartmentIdOrderByExpenseDateDesc(apartmentId, pageable)
                .map(this::toDto);
    }

    @Transactional
    public ExpenseDto createExpense(CreateExpenseRequest req) {
        Apartment apt = accessControlService.requireApartmentManagerOrAdmin(req.apartmentId());
        User user = userRepository.findById(securityUtils.getCurrentUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Expense expense = new Expense();
        expense.setExpenseCode("EXP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        expense.setApartment(apt);
        expense.setCategory(req.category());
        expense.setDescription(req.description().trim());
        expense.setAmount(req.amount());
        expense.setPaymentMethod(req.paymentMethod() != null ? req.paymentMethod() : "MANUAL");
        expense.setPaymentStatus(req.paymentStatus() != null ? req.paymentStatus() : PaymentStatus.PAID);
        expense.setExpenseDate(req.expenseDate() != null ? req.expenseDate() : Instant.now());
        expense.setCreatedBy(user);

        if (expense.getPaymentStatus() == PaymentStatus.PAID) {
            PaymentGateway.PaymentGatewayResult res = paymentGateway.processPayment(
                    apt.getId(), null, req.amount(), expense.getPaymentMethod());
            Payment payment = new Payment();
            payment.setApartment(apt);
            payment.setAmount(req.amount());
            payment.setPaymentMethod(expense.getPaymentMethod());
            payment.setPaymentProvider(res.provider());
            payment.setPaymentStatus(PaymentStatus.PAID);
            payment.setTransactionReference(res.transactionReference());
            payment.setSimulated(true);
            payment.setPaidAt(Instant.now());
            payment = paymentRepository.save(payment);
            expense.setPayment(payment);
            expense.setTransactionReference(res.transactionReference());
        }

        return toDto(expenseRepository.save(expense));
    }

    @Transactional
    public ExpenseDto simulatePayment(Long expenseId) {
        Expense expense = expenseRepository.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense not found"));
        accessControlService.requireApartmentManagerOrAdmin(expense.getApartment().getId());

        if (expense.getPaymentStatus() == PaymentStatus.PAID) {
            return toDto(expense);
        }
        PaymentGateway.PaymentGatewayResult res = paymentGateway.processPayment(
                expense.getApartment().getId(),
                expense.getBooking() != null ? expense.getBooking().getId() : null,
                expense.getAmount(),
                "SIMULATED_UPI");

        Payment payment = new Payment();
        payment.setApartment(expense.getApartment());
        payment.setBooking(expense.getBooking());
        payment.setAmount(expense.getAmount());
        payment.setPaymentMethod("SIMULATED_UPI");
        payment.setPaymentProvider(res.provider());
        payment.setPaymentStatus(PaymentStatus.PAID);
        payment.setTransactionReference(res.transactionReference());
        payment.setSimulated(true);
        payment.setPaidAt(Instant.now());
        payment = paymentRepository.save(payment);

        expense.setPayment(payment);
        expense.setPaymentStatus(PaymentStatus.PAID);
        expense.setTransactionReference(res.transactionReference());
        return toDto(expenseRepository.save(expense));
    }

    private ExpenseDto toDto(Expense e) {
        return new ExpenseDto(
                e.getId(), e.getExpenseCode(), e.getApartment().getId(), e.getApartment().getName(),
                e.getBooking() != null ? e.getBooking().getId() : null,
                e.getCategory(), e.getDescription(), e.getAmount(),
                e.getPaymentMethod(), e.getPaymentStatus(), e.getTransactionReference(), e.getExpenseDate());
    }
}
