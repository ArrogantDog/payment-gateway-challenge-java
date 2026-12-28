package com.checkout.payment.gateway.workflow;

import java.util.List;

public class Workflow<C> {
  private final WorkflowType type;
  private final List<WorkflowTask<C>> tasks;

  public Workflow(WorkflowType type, List<WorkflowTask<C>> tasks) {
    this.type = type;
    this.tasks = List.copyOf(tasks);
  }

  public WorkflowType getType() {
    return type;
  }

  public List<WorkflowTask<C>> getTasks() {
    return tasks;
  }
}
