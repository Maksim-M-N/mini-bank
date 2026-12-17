package mikhailov.dev.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mikhailov.dev.domain.enums.CurrencyCode;
import mikhailov.dev.service.AccountService;
import mikhailov.dev.web.dto.request.UpdateAccountStatusRequest;
import mikhailov.dev.web.dto.response.AccountResponse;
import mikhailov.dev.web.mapper.AccountWebMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
public class AccountController {
    private final AccountService accountService;
    private final AccountWebMapper accountWebMapper;

    @GetMapping("/{accountNumber}")
    public AccountResponse getByAccountNumber(@PathVariable String accountNumber) {
        log.debug("Fetching account by number: {}", accountNumber);
        return accountWebMapper.toResponse(accountService.getByAccountNumber(accountNumber));
    }

    @GetMapping("/client/{clientId}")
    public List<AccountResponse> getAccountsByClientId(@PathVariable Long clientId) {
        log.debug("Fetching accounts for client: {}", clientId);
        return accountWebMapper.toResponseList(accountService.getAccountsByClientId(clientId));
    }

    @GetMapping("/active")
    public List<AccountResponse> getActiveAccounts() {
        log.debug("Fetching active accounts");
        return accountWebMapper.toResponseList(accountService.getActiveAccounts());
    }

    @GetMapping("/blocked")
    public List<AccountResponse> getBlockedAccounts() {
        log.debug("Fetching blocked accounts");
        return accountWebMapper.toResponseList(accountService.getBlockedAccounts());
    }

    @GetMapping
    public List<AccountResponse> getAccountsByCurrency(@RequestParam CurrencyCode currency) {
        log.debug("Fetching accounts by currency: {}", currency);
        return accountWebMapper.toResponseList(accountService.getAccountsByCurrency(currency));
    }

    @GetMapping("/search")
    public List<AccountResponse> getAccountsWithBalanceGreaterThan(@RequestParam BigDecimal minBalance) {
        log.debug("Fetching accounts with balance greater than {}", minBalance);
        return accountWebMapper.toResponseList(accountService.getAccountsWithBalanceGreaterThan(minBalance));
    }

    @PatchMapping("/{accountId}/status")
    public ResponseEntity<Void> updateStatus(@PathVariable Long accountId,
                                             @RequestBody @Valid UpdateAccountStatusRequest request) {
        log.debug("Updating account status: accountId={}, status={}", accountId, request.status());
        accountService.updateStatus(accountId, request.status());

        return ResponseEntity.noContent().build();
    }
}
