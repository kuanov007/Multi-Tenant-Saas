package uz.azamatkuanov.multi_tenant.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.azamatkuanov.multi_tenant.model.dto.CreateExpenseRequest;
import uz.azamatkuanov.multi_tenant.model.dto.expense.ExpenseResponse;
import uz.azamatkuanov.multi_tenant.model.entity.Expense;
import uz.azamatkuanov.multi_tenant.model.entity.User;
import uz.azamatkuanov.multi_tenant.model.enums.PaymentType;
import uz.azamatkuanov.multi_tenant.repository.ExpenseRepository;
import uz.azamatkuanov.multi_tenant.repository.UserRepository;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;

    @Transactional
    public Expense createExpense(CreateExpenseRequest request, Long companyId, Long userId) {
        if (request.paymentType() == PaymentType.DEBT) {
            throw new IllegalArgumentException("Rasxod uchun DEBT (qarzga) to'lov turi ruxsat etilmaydi");
        }

        User user = userRepository.findByIdAndCompanyIdAndDeletedFalse(userId, companyId)
                .orElseThrow(() -> new IllegalArgumentException("Foydalanuvchi topilmadi"));

        Expense expense = Expense.builder()
                .company(user.getCompany())
                .user(user)
                .title(request.title().trim())
                .amount(request.amount())
                .paymentType(request.paymentType())
                .note(request.note())
                .build();

        return expenseRepository.save(expense);
    }

    @Transactional(readOnly = true)
    public List<Expense> getCompanyExpenses(Long companyId, Instant from, Instant to) {
        return expenseRepository.findAllByCompanyAndDateRange(companyId, from, to);
    }

    @Transactional(readOnly = true)
    public List<Expense> getUserExpenses(Long companyId, Long userId, Instant from, Instant to) {
        return expenseRepository.findAllByUserAndDateRange(companyId, userId, from, to);
    }

    @Transactional(readOnly = true)
    public Page<ExpenseResponse> getExpenses(Long companyId, Instant from, Instant to, Pageable pageable) {
        return expenseRepository
                .findAllByCompanyIdAndCreatedAtBetween(companyId, from, to, pageable)
                .map(ExpenseResponse::from);
    }
}