package in.devigo.ilearn.service;

import in.devigo.ilearn.dto.ClassroomRequest;
import in.devigo.ilearn.dto.ClassroomResponse;
import in.devigo.ilearn.entity.Classroom;
import in.devigo.ilearn.exception.ResourceNotFound;
import in.devigo.ilearn.repository.ClassroomRepository;
import in.devigo.ilearn.util.ClassCodeGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ClassroomService {

    private final ClassroomRepository repo;

    public ClassroomResponse createClassroom(
            ClassroomRequest request
    ){
        Classroom classroom = Classroom.builder()
                .name(request.name())
                .description(request.description())
                .classCode(generateUniqueClassCode())
                .subject(request.subject())
                .build();

        Classroom saved = repo.save(classroom);

        return mapToResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ClassroomResponse> getAllClassrooms() {

        return repo.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ClassroomResponse getClassroomById(Long id) {

        Classroom classroom = findClassroomById(id);

        return mapToResponse(classroom);
    }

    public ClassroomResponse updateClassroom(
            Long id, ClassroomRequest request) {

        Classroom classroom = findClassroomById(id);

        classroom.setName(request.name());
        classroom.setDescription(request.description());
        classroom.setSubject(request.subject());

        return mapToResponse(classroom);
    }

    public void deleteClassroom(Long id) {

        Classroom classroom = findClassroomById(id);

        repo.delete(classroom);
    }

    private Classroom findClassroomById(Long id) {

        return repo.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFound(
                                "Classroom not found with ID: " + id
                        )
                );
    }

    private String generateUniqueClassCode() {

        for (int attempt = 0; attempt < 10; attempt++) {

            String code = ClassCodeGenerator.generateCode();

            if (!repo.existsByClassCode(code)) {
                return code;
            }
        }

        throw new IllegalStateException(
                "Unable to generate unique classroom code"
        );
    }

    private ClassroomResponse mapToResponse(
            Classroom classroom) {

        return new ClassroomResponse(
                classroom.getId(),
                classroom.getName(),
                classroom.getDescription(),
                classroom.getSubject(),
                classroom.getClassCode(),
                classroom.getCreatedAt()
        );
    }

}
