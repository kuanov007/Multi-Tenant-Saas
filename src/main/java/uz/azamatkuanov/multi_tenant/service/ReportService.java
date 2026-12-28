package uz.azamatkuanov.multi_tenant.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.azamatkuanov.multi_tenant.model.dto.report.ProfitReportResponse;
import uz.azamatkuanov.multi_tenant.model.enums.PaymentType;
import uz.azamatkuanov.multi_tenant.repository.ExpenseRepository;
import uz.azamatkuanov.multi_tenant.repository.SaleRepository;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final SaleRepository saleRepository;
    private final ExpenseRepository expenseRepository;

    @Transactional(readOnly = true)
    public ProfitReportResponse getProfitReport(Long companyId, LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("'from' sanasi 'to' sanasidan katta bo'lmasligi kerak");
        }

        Instant start = from.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant end = to.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();

        BigDecimal totalRevenue = saleRepository.sumRevenue(companyId, start, end);
        BigDecimal totalCost = saleRepository.sumCost(companyId, start, end);
        BigDecimal totalExpenses = expenseRepository.sumExpenses(companyId, start, end);

        BigDecimal grossProfit = totalRevenue.subtract(totalCost);
        BigDecimal netProfit = grossProfit.subtract(totalExpenses);

        Map<PaymentType, BigDecimal> byPaymentType = new EnumMap<>(PaymentType.class);
        for (PaymentType type : PaymentType.values()) {
            byPaymentType.put(type, BigDecimal.ZERO);
        }

        List<Object[]> rows = saleRepository.sumRevenueByPaymentType(companyId, start, end);
        for (Object[] row : rows) {
            PaymentType type = (PaymentType) row[0];
            BigDecimal amount = (BigDecimal) row[1];
            byPaymentType.put(type, amount);
        }

        return new ProfitReportResponse(
                from,
                to,
                totalRevenue,
                totalCost,
                totalExpenses,
                grossProfit,
                netProfit,
                byPaymentType
        );
    }
}