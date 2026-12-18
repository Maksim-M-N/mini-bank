package mikhailov.dev.web.mapper;

import mikhailov.dev.domain.Account;
import mikhailov.dev.web.dto.response.AccountResponse;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AccountWebMapper {
    public AccountResponse toResponse(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getClient().getId(),
                account.getClient().getFullName(),
                account.getAccountNumber(),
                account.getCurrencyCode(),
                account.getBalance(),
                account.getStatus(),
                account.getOpenedAt(),
                account.getClosedAt()
        );
    }

    public List<AccountResponse> toResponseList(List<Account> accounts) {
        return accounts.stream()
                .map(this::toResponse)
                .toList();
    }
}
