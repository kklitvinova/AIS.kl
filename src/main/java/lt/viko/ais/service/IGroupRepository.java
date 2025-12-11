package lt.viko.ais.service;

import lt.viko.ais.domain.Group;
import java.util.List;

public interface IGroupRepository {
    List<Group> getAll();
    Group getById(int id);
    void add(Group group);
    void update(Group group);
    void delete(int id);
}
