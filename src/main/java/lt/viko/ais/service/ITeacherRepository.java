package lt.viko.ais.service;

import lt.viko.ais.domain.Teacher;
import java.util.List;

public interface ITeacherRepository {
    List<Teacher> getAll();
    Teacher getById(int id);
    Teacher getByUserId(int userId);
    void add(Teacher teacher);
    void delete(int id);
}