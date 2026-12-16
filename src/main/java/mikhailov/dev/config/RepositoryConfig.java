package mikhailov.dev.config;

import mikhailov.dev.dao.hibernate.HibernateAccountRepository;
import mikhailov.dev.dao.hibernate.HibernateTransferRepository;
import mikhailov.dev.dao.jdbc.JdbcAccountRepository;
import mikhailov.dev.dao.jdbc.JdbcTransferRepository;
import mikhailov.dev.repository.AccountRepository;
import mikhailov.dev.repository.TransferRepository;
import org.hibernate.SessionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import javax.sql.DataSource;

@Configuration
public class RepositoryConfig {

    @Bean
    @Profile("hibernate")
    public AccountRepository hibernateAccountRepository(SessionFactory sessionFactory) {
        return new HibernateAccountRepository(sessionFactory);
    }

    @Bean
    @Profile("hibernate")
    public TransferRepository hibernateTransferRepository(SessionFactory sessionFactory) {
        return new HibernateTransferRepository(sessionFactory);
    }

    @Bean
    @Profile("jdbc")
    public JdbcConnectionFactory jdbcConnectionFactory(DataSource dataSource) {
        return new JdbcConnectionFactory(dataSource);
    }

    @Bean
    @Profile("jdbc")
    public AccountRepository jdbcAccountRepository(JdbcConnectionFactory connectionFactory) {
        return new JdbcAccountRepository(connectionFactory);
    }

    @Bean
    @Profile("jdbc")
    public TransferRepository jdbcTransferRepository(JdbcConnectionFactory connectionFactory) {
        return new JdbcTransferRepository(connectionFactory);
    }
}
