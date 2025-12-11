package lt.viko.ais.service;

import lt.viko.ais.domain.Grade;
import java.util.List;

public interface IGradeRepository {
    List<Grade> getAll();
    List<Grade> getByStudentId(int studentId);
    List<Grade> getByTeacherId(int teacherId);
    void add(Grade grade);
    void update(Grade grade);
    void delete(int id);
}
