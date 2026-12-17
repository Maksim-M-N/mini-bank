package mikhailov.dev.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import mikhailov.dev.domain.enums.CurrencyCode;
import mikhailov.dev.service.AccountService;
import mikhailov.dev.web.dto.request.UpdateAccountStatusRequest;
import mikhailov.dev.web.dto.response.AccountResponse;
import mikhailov.dev.web.mapper.AccountWebMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
public class AccountController {
    private final AccountService accountService;
    private final AccountWebMapper accountWebMapper;

    @GetMapping("/{accountNumber}")
    public AccountResponse getByAccountNumber(@PathVariable String accountNumber) {
        return accountWebMapper.toResponse(accountService.getByAccountNumber(accountNumber));
    }

    @GetMapping("/client/{clientId}")
    public List<AccountResponse> getAccountsByClientId(@PathVariable Long clientId) {
        return accountWebMapper.toResponseList(accountService.getAccountsByClientId(clientId));
    }

    @GetMapping("/active")
    public List<AccountResponse> getActiveAccounts() {
        return accountWebMapper.toResponseList(accountService.getActiveAccounts());
    }

    @GetMapping("/blocked")
    public List<AccountResponse> getBlockedAccounts() {
        return accountWebMapper.toResponseList(accountService.getBlockedAccounts());
    }

    @GetMapping
    public List<AccountResponse> getAccountsByCurrency(@RequestParam CurrencyCode currency) {
        return accountWebMapper.toResponseList(accountService.getAccountsByCurrency(currency));
    }

    @GetMapping("/search")
    public List<AccountResponse> getAccountsWithBalanceGreaterThan(@RequestParam BigDecimal minBalance) {
        return accountWebMapper.toResponseList(accountService.getAccountsWithBalanceGreaterThan(minBalance));
    }

    @PatchMapping("/{accountId}/status")
    public ResponseEntity<Void> updateStatus(@PathVariable Long accountId,
                                             @RequestBody @Valid UpdateAccountStatusRequest request) {
        accountService.updateStatus(accountId, request.status());

        return ResponseEntity.noContent().build();
    }
}
