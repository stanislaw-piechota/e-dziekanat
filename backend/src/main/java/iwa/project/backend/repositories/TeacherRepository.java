package iwa.project.backend.repositories;

import iwa.project.backend.models.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface TeacherRepository extends JpaRepository<Teacher, Long> {
    @Query("SELECT t.user.role FROM Teacher t WHERE t.user.email = :teacherEmail")
    String findUserRoleByTeacherEmail(@Param("teacherEmail") String email);

    Teacher findTeacherByUserEmail(String userEmail);
}
