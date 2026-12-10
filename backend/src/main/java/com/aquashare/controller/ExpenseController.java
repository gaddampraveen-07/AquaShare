package com.aquashare.controller;

import com.aquashare.service.ExpenseService;
import com.aquashare.service.ExpenseService.CreateExpenseRequest;
import com.aquashare.service.ExpenseService.ExpenseDto;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @GetMapping
    public ResponseEntity<Page<ExpenseDto>> getExpenses(@RequestParam Long apartmentId, Pageable pageable) {
        return ResponseEntity.ok(expenseService.getExpenses(apartmentId, pageable));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('APARTMENT_MANAGER', 'ADMIN')")
    public ResponseEntity<ExpenseDto> createExpense(@Valid @RequestBody CreateExpenseRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(expenseService.createExpense(request));
    }

    @PostMapping("/{id}/simulate-payment")
    @PreAuthorize("hasAnyRole('APARTMENT_MANAGER', 'ADMIN')")
    public ResponseEntity<ExpenseDto> simulatePayment(@PathVariable Long id) {
        return ResponseEntity.ok(expenseService.simulatePayment(id));
    }
}
