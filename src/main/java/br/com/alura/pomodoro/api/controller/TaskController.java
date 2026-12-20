package br.com.alura.pomodoro.api.controller;

import br.com.alura.pomodoro.api.dto.TaskRequestDTO;
import br.com.alura.pomodoro.api.dto.TaskResponseDTO;
import br.com.alura.pomodoro.api.model.Task;
import br.com.alura.pomodoro.api.repository.TaskRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskRepository taskRepository;

    public TaskController(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @GetMapping
    public ResponseEntity<List<Task>> getTasks(@RequestParam(required = false) Boolean completed) {
        if (completed == null) {
            return ResponseEntity.ok(taskRepository.findAll());
        }
        return ResponseEntity.ok(taskRepository.findByCompleted(completed));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Task> getTaskById(@PathVariable Long id) {
        return taskRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<TaskResponseDTO> createTask(@Valid @RequestBody TaskRequestDTO dto) {
        Task task = toEntity(dto);
        Task saved = taskRepository.save(task);
        return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> updateTask(@PathVariable Long id, @Valid @RequestBody TaskRequestDTO dto) {
        return taskRepository.findById(id)
                .map(existing -> {
                    existing.setTitle(dto.title());
                    existing.setCompleted(dto.completed());
                    Task saved = taskRepository.save(existing);
                    return ResponseEntity.ok(toDTO(saved));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        if (taskRepository.existsById(id)) {
            taskRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    private TaskResponseDTO toDTO(Task task) {
        return new TaskResponseDTO(task.getId(), task.getTitle(), task.getCompleted());
    }

    private Task toEntity(TaskRequestDTO dto){
        Task task = new Task();
        task.setTitle(dto.title());
        task.setCompleted(dto.completed() != null ? dto.completed() : false);
        return task;
    }

}
