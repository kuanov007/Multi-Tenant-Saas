package uz.azamatkuanov.multi_tenant.model.dto.report;

import uz.azamatkuanov.multi_tenant.model.enums.PaymentType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public record ProfitReportResponse(
        LocalDate from,
        LocalDate to,
        BigDecimal totalRevenue,
        BigDecimal totalCost,
        BigDecimal totalExpenses,
        BigDecimal grossProfit,
        BigDecimal netProfit,
        Map<PaymentType, BigDecimal> revenueByPaymentType
) {}