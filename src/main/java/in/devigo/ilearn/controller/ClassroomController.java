package in.devigo.ilearn.controller;

import in.devigo.ilearn.dto.ClassroomRequest;
import in.devigo.ilearn.dto.ClassroomResponse;
import in.devigo.ilearn.service.ClassroomService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/classrooms")
@RequiredArgsConstructor
public class ClassroomController {

    private final ClassroomService service;

    @PostMapping
    public ResponseEntity<ClassroomResponse> createClassroom(
            @Valid @RequestBody ClassroomRequest request) {

        var response = service.createClassroom(request);

        var location = URI.create(
                "/api/v1/classrooms/" + response.id()
        );

        return ResponseEntity
                .created(location)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<ClassroomResponse>> getAllClassrooms(){
        return ResponseEntity
                .ok(
                        service.getAllClassrooms()
                );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClassroomResponse> getClassroom(
            @PathVariable("id") Long id
    ){
        return ResponseEntity
                .ok(
                        service.getClassroomById(id)
                );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClassroomResponse> updateClassroom(
            @PathVariable("id") Long id,
            @Valid @RequestBody ClassroomRequest req
    ){
        return ResponseEntity
                .ok(
                        service.updateClassroom(id, req)
                );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClassroom(
            @PathVariable("id") Long id
    ){
        service.deleteClassroom(id);
        return ResponseEntity.noContent().build();
    }
}
