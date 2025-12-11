package lt.viko.ais.service;

import lt.viko.ais.domain.Student;
import java.util.List;

public interface IStudentRepository {
    List<Student> getAll();
    Student getById(int id);
    void add(Student student);
    void update(Student student);
    void delete(int id);
    Student getByUserId(int userId);
}