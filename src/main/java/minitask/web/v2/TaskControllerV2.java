package minitask.web.v2;

import minitask.domain.SimpleTask;
import minitask.web.CreateTaskDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/v2/tasks")
public class TaskControllerV2 {
   private final AtomicLong sequence = new AtomicLong(0);

   @PostMapping
   public ResponseEntity<SimpleTask> create(@RequestBody CreateTaskDTO body) {
      long id = sequence.incrementAndGet();
      SimpleTask task = new SimpleTask(id, body.title(), false);
      return ResponseEntity.created(URI.create("/v2/tasks/" + id)).body(task);
   }
}