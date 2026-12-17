package mikhailov.dev.config;


import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;

@ConfigurationProperties(prefix = "bank")
@Validated
public record BankProperties(@Valid @NotNull Transfer transfer, @NotNull Audit audit) {
    public record Transfer(
            @NotNull @Positive BigDecimal maxAmount,
            boolean allowSameCurrencyOnly
    ) {}

    public record Audit(boolean enabled) {}
}
