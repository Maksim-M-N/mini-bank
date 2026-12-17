package mikhailov.dev.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mikhailov.dev.domain.Transfer;
import mikhailov.dev.service.TransferService;
import mikhailov.dev.web.dto.request.CreateTransferRequest;
import mikhailov.dev.web.dto.response.TransferResponse;
import mikhailov.dev.web.mapper.TransferWebMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/transfers")
@RequiredArgsConstructor
public class TransferController {
    private final TransferService transferService;
    private final TransferWebMapper transferWebMapper;

    @GetMapping("/account/{accountId}")
    public List<TransferResponse> getTransfersByAccountId(@PathVariable Long accountId) {
        return transferWebMapper.toResponseList(transferService.getTransfersByAccountId(accountId));
    }

    @GetMapping("/account/{accountId}/outgoing")
    public List<TransferResponse> getOutgoingTransfers(@PathVariable Long accountId) {
        return transferWebMapper.toResponseList(transferService.getOutgoingTransfers(accountId));
    }

    @GetMapping("/account/{accountId}/incoming")
    public List<TransferResponse> getIncomingTransfers(@PathVariable Long accountId) {
        return transferWebMapper.toResponseList(transferService.getIncomingTransfers(accountId));
    }

    @GetMapping("/successful")
    public List<TransferResponse> getSuccessfulTransfers() {
        return transferWebMapper.toResponseList(transferService.getSuccessfulTransfers());
    }

    @GetMapping("/without-comment")
    public List<TransferResponse> getTransfersWithoutComment() {
        return transferWebMapper.toResponseList(transferService.getTransfersWithoutComment());
    }

    @GetMapping("/large")
    public List<TransferResponse> getLargeTransfers(@RequestParam BigDecimal minAmount) {
        return transferWebMapper.toResponseList(transferService.getLargeTransfers(minAmount));
    }

    @PostMapping
    public ResponseEntity<TransferResponse> createTransfer(@RequestBody @Valid CreateTransferRequest request) {
        Transfer transfer = transferService.transfer(
                request.fromAccountNumber(),
                request.toAccountNumber(),
                request.amount(),
                request.comment()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(transferWebMapper.toResponse(transfer));
    }
}
