package iwa.project.backend.services;

import iwa.project.backend.dto.incoming.StudentSignUpRequest;
import iwa.project.backend.dto.incoming.TeacherSignUpRequest;
import iwa.project.backend.dto.outgoing.SignInResponse;
import iwa.project.backend.models.Role;
import iwa.project.backend.models.Student;
import iwa.project.backend.models.Teacher;
import iwa.project.backend.models.User;
import iwa.project.backend.repositories.StudentRepository;
import iwa.project.backend.repositories.TeacherRepository;
import iwa.project.backend.repositories.UserRepository;
import iwa.project.backend.security.JwtProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class AuthService {
    @Autowired private UserRepository userRepository;
    @Autowired private StudentRepository studentRepository;
    @Autowired private TeacherRepository teacherRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private JwtProvider jwtProvider;
    @Autowired private DaoAuthenticationProvider daoAuthenticationProvider;

    public User createUser(String email, String password, Role role) {
        return new User(email, passwordEncoder.encode(password), role);
    }

    public boolean userExistsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    public void createStudent(StudentSignUpRequest data){
        User user = this.createUser(data.email(),  data.password(), data.role());
        userRepository.save(user);
        Student student = new Student();
        student.setUser(user);
        student.setFirstName(data.firstName());
        student.setLastName(data.lastName());
        student.setMajor(data.major());
        student.setSemester(data.semester());
        student.setSubjects(new ArrayList<>());
        student.setGrades(new ArrayList<>());
        user.setStudent(studentRepository.save(student));
        userRepository.save(user);
    }

    public void createTeacher(TeacherSignUpRequest data){
        User user = new User(data.email(), passwordEncoder.encode(data.password()), data.role());
        userRepository.save(user);
        Teacher teacher = new Teacher();
        teacher.setUser(user);
        teacher.setFirstName(data.firstName());
        teacher.setLastName(data.lastName());
        teacher.setContactHours(data.contactHours());
        teacher.setTitle(data.title());
        teacher.setSubjects(new ArrayList<>());
        user.setTeacher(teacherRepository.save(teacher));
        userRepository.save(user);
    }

    public SignInResponse authorizeUser(String email, String password) throws AuthenticationException {
        Authentication authentication = daoAuthenticationProvider.authenticate(
                new UsernamePasswordAuthenticationToken(email, password)
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtProvider.generateToken(authentication);
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        GrantedAuthority authority = userDetails.getAuthorities().iterator().next();
        return SignInResponse.fromUser(jwt, email, authority.getAuthority());
    }

    public String getRequesterEmail() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    public User getRequester() {
        return userRepository.findByEmail(this.getRequesterEmail()).orElse(null);
    }
}
