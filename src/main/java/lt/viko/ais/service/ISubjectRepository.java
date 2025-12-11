package lt.viko.ais.service;

import lt.viko.ais.domain.Subject;
import java.util.List;

public interface ISubjectRepository {
    List<Subject> getAll();
    Subject getById(int id);
    void add(Subject subject);
    void update(Subject subject);
    void delete(int id);
    List<Subject> getByTeacherId(int teacherId);
    List<Subject> getByGroupId(int groupId);
}