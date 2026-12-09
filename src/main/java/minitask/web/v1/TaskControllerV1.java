package minitask.web.v1;

import minitask.domain.SimpleTask;
import minitask.web.CreateTaskDTO;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/v1/tasks")
public class TaskControllerV1 {
    private final List<SimpleTask> tasks = new ArrayList<>();
    private final AtomicLong sequence = new AtomicLong(0);

   @PostMapping
   @ResponseStatus(HttpStatus.CREATED)
   public SimpleTask create(@RequestBody CreateTaskDTO body) {
      SimpleTask task = new SimpleTask(sequence.incrementAndGet(), body.title(), false);
      tasks.add(task);
      return task;
   }

   @GetMapping
   public List<SimpleTask> list() {
      return tasks;
   }
}