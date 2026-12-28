package com.checkout.payment.gateway.workflow;

import java.util.concurrent.TimeUnit;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class WorkflowExecutor {
  private static final Logger LOG = LoggerFactory.getLogger(WorkflowExecutor.class);

  public <C> void execute(Workflow<C> workflow, C context) {
    for (WorkflowTask<C> task : workflow.getTasks()) {
      executeTask(task, context);
      if (context instanceof WorkflowContext workflowContext
          && workflowContext.isWorkflowCompleted()) {
        break;
      }
    }
  }

  private <C> void executeTask(WorkflowTask<C> task, C context) {
    String taskName = task.getClass().getSimpleName();
    long startedAt = System.nanoTime();

    LOG.info("Task started: task={}", taskName);

    try {
      task.execute(context);
      LOG.info("Task completed: task={}", taskName);
    } catch (RuntimeException exception) {
      LOG.error("Task failed: task={}", taskName, exception);
      throw exception;
    } finally {
      LOG.info(
          "Task finished: task={}, durationMs={}",
          taskName,
          TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt));
    }
  }
}
