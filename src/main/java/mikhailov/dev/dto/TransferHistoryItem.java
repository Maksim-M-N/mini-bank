package mikhailov.dev.dto;

import mikhailov.dev.domain.Transfer;
import mikhailov.dev.domain.enums.TransferDirection;

public record TransferHistoryItem(
        Transfer transfer,
        TransferDirection direction
) {}