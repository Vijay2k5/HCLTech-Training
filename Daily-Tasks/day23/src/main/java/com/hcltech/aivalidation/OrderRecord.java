package com.hcltech.aivalidation;

import java.math.BigDecimal;

public record OrderRecord(
        String orderId,
        String customerName,
        String category,
        String status,
        BigDecimal amount
) {}