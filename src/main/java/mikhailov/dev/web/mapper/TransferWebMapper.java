package mikhailov.dev.web.mapper;

import mikhailov.dev.domain.Transfer;
import mikhailov.dev.service.command.TransferCommand;
import mikhailov.dev.web.dto.request.CreateTransferRequest;
import mikhailov.dev.web.dto.response.TransferResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class TransferWebMapper {
    public TransferResponse toResponse(Transfer transfer) {
        return new TransferResponse(
                transfer.getId(),
                transfer.getFromAccount().getAccountNumber(),
                transfer.getToAccount().getAccountNumber(),
                transfer.getAmount(),
                transfer.getStatus(),
                transfer.getComment(),
                transfer.getCreatedAt()
        );
    }

    public List<TransferResponse> toResponseList(List<Transfer> transfers) {
        return transfers.stream()
                .map(this::toResponse)
                .toList();
    }

    public TransferCommand toCommand(CreateTransferRequest request) {
        return new TransferCommand(
                request.fromAccountNumber(),
                request.toAccountNumber(),
                request.amount(),
                request.comment()
        );
    }
}