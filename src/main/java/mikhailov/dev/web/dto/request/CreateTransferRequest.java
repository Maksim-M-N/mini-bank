package mikhailov.dev.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CreateTransferRequest(
        @NotBlank @Size(max = 34) String fromAccountNumber,
        @NotBlank @Size(max = 34) String toAccountNumber,
        @NotNull @Positive BigDecimal amount,
        @Size(max = 255) String comment
) {}
