package iwa.project.backend.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

@Entity
@Getter @Setter
@AllArgsConstructor @NoArgsConstructor
public class Grade {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Min(value = 2) @Max(value = 5) @NotNull
    private Float value;

    @Min(value=0) @Max(value = 1)
    private Float weight;

    @ManyToOne
    private Teacher teacher;

    @NotBlank
    private String assignment;

    private String comment;

    @ManyToOne
    private Subject subject;

    public Map<String, Object> getSemiPrivateInfo() {
        Map<String, Object> map = new HashMap<>();
        map.put("id", id);
        map.put("value", value);
        map.put("weight", weight);
        map.put("assignment", assignment);
        map.put("comment", comment);
        map.put("teacher", teacher != null ? teacher.getBaseInfo() : null);
        map.put("subject", subject.getBaseInfo());
        return map;
    }
}
