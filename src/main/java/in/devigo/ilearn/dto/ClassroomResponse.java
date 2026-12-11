package in.devigo.ilearn.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClassroomResponse {

    private Long id;
    private String name;
    private String description;
    private String subject;
    private Long classCode;
    private LocalDateTime createdAt;
}
