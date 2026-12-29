package uz.azamatkuanov.multi_tenant.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import uz.azamatkuanov.multi_tenant.model.dto.CreateExpenseRequest;
import uz.azamatkuanov.multi_tenant.model.dto.expense.ExpenseResponse;
import uz.azamatkuanov.multi_tenant.model.entity.Expense;
import uz.azamatkuanov.multi_tenant.security.UserPrincipal;
import uz.azamatkuanov.multi_tenant.service.ExpenseService;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@RestController
@RequestMapping("/api/expenses")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER', 'SELLER')")
    public ResponseEntity<Expense> createExpense(
            @Valid @RequestBody CreateExpenseRequest request,
            @AuthenticationPrincipal UserPrincipal user
    ) {
        Expense expense = expenseService.createExpense(request, user.getCompanyId(), user.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(expense);
    }

/*    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER', 'SUPER_ADMIN')")
    public ResponseEntity<List<Expense>> getCompanyExpenses(
            @AuthenticationPrincipal UserPrincipal user,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to
    ) {
        return ResponseEntity.ok(expenseService.getCompanyExpenses(user.getCompanyId(), from, to));
    }*/

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('OWNER', 'SUPER_ADMIN') or (hasRole('SELLER') and #userId == authentication.principal.id)")
    public ResponseEntity<List<Expense>> getUserExpenses(
            @PathVariable Long userId,
            @AuthenticationPrincipal UserPrincipal user,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to
    ) {
        return ResponseEntity.ok(expenseService.getUserExpenses(user.getCompanyId(), userId, from, to));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER', 'SUPER_ADMIN')")
    public ResponseEntity<Page<ExpenseResponse>> getAll(
            @AuthenticationPrincipal UserPrincipal user,
            @RequestParam(required = false) Instant from,
            @RequestParam(required = false) Instant to,
            @PageableDefault(size = 15) Pageable pageable
    ) {
        Instant end = (to != null) ? to : Instant.now();
        Instant start = (from != null) ? from : end.minus(30, ChronoUnit.DAYS);
        return ResponseEntity.ok(expenseService.getExpenses(user.getCompanyId(), start, end, pageable));
    }
}