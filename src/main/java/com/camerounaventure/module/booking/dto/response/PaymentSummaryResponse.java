package com.camerounaventure.module.booking.dto.response;

import com.camerounaventure.shared.enums.PaymentMethod;
import com.camerounaventure.shared.enums.PaymentStatus;
import com.camerounaventure.shared.enums.PaymentType;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class PaymentSummaryResponse {
    private String id;
    private BigDecimal amount;
    private String currency;
    private PaymentType type;
    private PaymentStatus status;
    private PaymentMethod paymentMethod;
    private LocalDateTime paidAt;
}
