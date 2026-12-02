package jm.task.core.jdbc.dao;

import jm.task.core.jdbc.model.User;
import jm.task.core.jdbc.util.Util;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;

public class UserHibernateDaoImpl implements UserDao {

    private void doInTransaction(Session session, Runnable action) {
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            action.run();
            tx.commit();
        } catch (Exception e) {
            if (tx != null) {
                try {
                    tx.rollback();
                } catch (Exception rollbackEx) {
                    rollbackEx.printStackTrace();
                }
            }
            e.printStackTrace();
        }
    }

    @Override
    public void createUsersTable() {
        try (Session session = Util.getSessionFactory().openSession()) {
            doInTransaction(session, () -> session.createNativeQuery(
                    "CREATE TABLE IF NOT EXISTS users (" +
                            "id BIGINT NOT NULL AUTO_INCREMENT, " +
                            "name VARCHAR(45), " +
                            "last_name VARCHAR(45), " +
                            "age TINYINT, " +
                            "PRIMARY KEY (id))").executeUpdate());
        }
    }

    @Override
    public void dropUsersTable() {
        try (Session session = Util.getSessionFactory().openSession()) {
            doInTransaction(session, () ->
                    session.createNativeQuery("DROP TABLE IF EXISTS users").executeUpdate());
        }
    }

    @Override
    public void saveUser(String name, String lastName, byte age) {
        try (Session session = Util.getSessionFactory().openSession()) {
            doInTransaction(session, () ->
                    session.persist(new User(name, lastName, age)));
        }
    }

    @Override
    public void removeUserById(long id) {
        try (Session session = Util.getSessionFactory().openSession()) {
            doInTransaction(session, () -> {
                User user = session.get(User.class, id);
                if (user != null) {
                    session.remove(user);
                }
            });
        }
    }

    @Override
    public List<User> getAllUsers() {
        try (Session session = Util.getSessionFactory().openSession()) {
            return session.createQuery("FROM User", User.class).list();
        }
    }

    @Override
    public void cleanUsersTable() {
        try (Session session = Util.getSessionFactory().openSession()) {
            doInTransaction(session, () ->
                    session.createQuery("DELETE FROM User").executeUpdate());
        }
    }
}
