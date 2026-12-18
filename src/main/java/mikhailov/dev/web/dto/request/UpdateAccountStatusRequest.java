package mikhailov.dev.web.dto.request;

import jakarta.validation.constraints.NotNull;
import mikhailov.dev.domain.enums.AccountStatus;

public record UpdateAccountStatusRequest(
        @NotNull AccountStatus status
) {}
