package minitask.service;

import minitask.domain.Task;
import minitask.repository.TaskRepository;
import minitask.web.CreateTaskDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TaskServiceTest {

    private TaskRepository repository;
    private TaskService service;

    @BeforeEach
    void setUp() {
        repository = mock(TaskRepository.class);
        when(repository.save(any(Task.class))).thenAnswer(invocation -> invocation.getArgument(0));
        service = new TaskService(repository);
    }

    @Test
    void createStripsTitleEdges() {
        Task task = service.create(new CreateTaskDTO("  Repasar Spring Boot  "));

        assertThat(task.getTitle()).isEqualTo("Repasar Spring Boot");
    }

    @Test
    void createKeepsInnerSpacesAndStartsNotCompleted() {
        Task task = service.create(new CreateTaskDTO("Repasar Spring Boot"));

        assertThat(task.getTitle()).isEqualTo("Repasar Spring Boot");
        assertThat(task.isCompleted()).isFalse();
    }

    @Test
    void findByIdReturnsExistingTask() {
        Task stored = new Task("Leer capítulo 4");
        when(repository.findById(1L)).thenReturn(Optional.of(stored));

        assertThat(service.findById(1L)).isSameAs(stored);
    }

    @Test
    void findByIdThrowsWhenTaskDoesNotExist() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(TaskNotFoundException.class);
    }

    @Test
    void findAllReturnsRepositoryTasks() {
        List<Task> stored = List.of(new Task("Uno"), new Task("Dos"));
        when(repository.findAll()).thenReturn(stored);

        assertThat(service.findAll()).containsExactlyElementsOf(stored);
    }
}
