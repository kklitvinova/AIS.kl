package lt.viko.ais.service;

import lt.viko.ais.domain.User;
import java.util.List;

public interface IUserRepository {
    User findByUsername(String username);
    User findById(int id);
    List<User> getAll();
    void add(User user);
    void update(User user);
    void delete(int id);
}