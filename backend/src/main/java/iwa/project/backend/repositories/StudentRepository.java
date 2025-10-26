package iwa.project.backend.repositories;

import iwa.project.backend.models.Grade;
import iwa.project.backend.models.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findStudentByGradesContaining(Grade grade);
}
