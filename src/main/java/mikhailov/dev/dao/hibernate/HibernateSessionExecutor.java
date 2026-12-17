package mikhailov.dev.dao.hibernate;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.function.Consumer;
import java.util.function.Function;

public class HibernateSessionExecutor {
    private final SessionFactory sessionFactory;
    private final Session session;

    @PersistenceContext
    private EntityManager entityManager;

    public HibernateSessionExecutor(SessionFactory sessionFactory) {
        this(sessionFactory, null);
    }

    public HibernateSessionExecutor(SessionFactory sessionFactory, Session session) {
        this.sessionFactory = sessionFactory;
        this.session = session;
    }

    void executeInTransaction(Consumer<Session> action) {
        if (entityManager != null) {
            if (!entityManager.isJoinedToTransaction()) {
                throw new IllegalStateException(
                        "Для выполнения операции необходима активная транзакция Spring.");
            }

            Session currentSession = entityManager.unwrap(Session.class);
            action.accept(currentSession);
        } else if (session != null) {
            validateActiveSession();
            action.accept(session);
        } else {
            sessionFactory.inTransaction(action);
        }
    }

    <T> T executeQuery(Function<Session, T> action) {
        if (entityManager != null && entityManager.isJoinedToTransaction()) {
            Session currentSession = entityManager.unwrap(Session.class);
            return action.apply(currentSession);
        } else if (session != null) {
            validateActiveSession();
            return action.apply(session);
        } else {
            return sessionFactory.fromSession(action);
        }
    }

    <T> T executeInExistingTransaction(Function<Session, T> action) {
        if (entityManager != null && entityManager.isJoinedToTransaction()) {
            Session currentSession = entityManager.unwrap(Session.class);
            return action.apply(currentSession);
        } else {
            validateActiveSession();
            return action.apply(session);
        }
    }

    private void validateActiveSession() {
        if (session == null || !session.isOpen() || !session.getTransaction().isActive()) {
            throw new IllegalStateException(
                    "Для выполнения операции необходима открытая сессия с активной транзакцией.");
        }
    }
}
