package minitask.service;

import minitask.domain.Task;
import minitask.repository.TaskRepository;
import minitask.web.CreateTaskDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Task create(CreateTaskDTO dto) {
        return repository.save(new Task(dto.title().strip()));
    }

    @Transactional(readOnly = true)
    public Task findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<Task> findAll() {
        return repository.findAll();
    }
}
