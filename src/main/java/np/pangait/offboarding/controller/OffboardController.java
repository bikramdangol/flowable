package np.pangait.offboarding.controller;

import np.pangait.offboarding.constant.ApplicationConstant;
import np.pangait.offboarding.model.ApplicationState;
import np.pangait.offboarding.model.ProcessInfo;
import np.pangait.offboarding.model.TaskInfo;
import np.pangait.offboarding.service.OffboardService;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
public class OffboardController {

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private HistoryService historyService;

    @Autowired
    private OffboardService offboardService;



    @ResponseStatus(value = HttpStatus.OK)
    @RequestMapping(value = "/initiate/{processDefKey}/{approveType}", method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ProcessInfo initiateProcessAndSubmit(@PathVariable String processDefKey, @PathVariable String approveType) {
        // Start process instance

        ProcessInstance processInstance = offboardService.initiateProcessAndSubmit(processDefKey, approveType);
        return new ProcessInfo(processInstance.getProcessInstanceId(), processInstance.getProcessDefinitionKey());
//        Map<String, Object> variables = new HashMap<String, Object>();
//        variables.put("applicant", "bikram1");
//        System.out.println("new code 2");
//        ProcessInstance processInstance = runtimeService.startProcessInstanceByKey("buyACarRetry", variables);
//
//        System.out.println("process instance id: " + processInstance.getProcessInstanceId());
//        System.out.println("process id: " + processInstance.getId());
//        // First, the 'parent approval' should be active
//        Task task = taskService.createTaskQuery()
//                .processInstanceId(processInstance.getId())
//                .taskCandidateGroup("parent")
//                .singleResult();
//        //Assert.assertEquals("Telephone interview", task.getName());
//
//        // Completing the parent approval
//        Map<String, Object> taskVariables = new HashMap<String, Object>();
//        taskVariables.put("parentApproved", true);
////        runtimeService.setVariable(task.getProcessInstanceId(), "parentApproved", true);
//        taskService.complete(task.getId(), taskVariables);
//        System.out.println("Parent task completed");
// Remove local variable
        // var executions = runtimeService.createExecutionQuery()
        //        .processInstanceId(processId)
        //        .list();
        //for (Execution e : executions) {
        //    Object localVal = runtimeService.getVariableLocal(e.getId(), "parentApproved");
        //    if (localVal != null) {
        //        runtimeService.removeVariableLocal(e.getId(), "parentApproved");
        //        break;
        //    }
        //}
//        //Finance approval
//
//        task = taskService.createTaskQuery()
//                .processInstanceId(processInstance.getId())
//                .taskCandidateGroup("finance")
//                .singleResult();
//
//        taskVariables = new HashMap<String, Object>();
//        taskVariables.put("financeApproved", true);
//        taskService.complete(task.getId(), taskVariables);
//
//Execution oldExec = runtimeService.createExecutionQuery()
//        .processInstanceId(processInstanceId)
//        .activityId("parentApproval")
//        .singleResult();

        // Verify process completed
//        long count = historyService.createHistoricProcessInstanceQuery().finished().count();
//        Assert.assertEquals(1, count);
    }

    @ResponseStatus(value = HttpStatus.OK)
    @RequestMapping(value = "/activetasks", method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public List<TaskInfo> getActiveTasks() {
        return offboardService.getActiveTasksInfo();
    }

    @ResponseStatus(value = HttpStatus.OK)
    @RequestMapping(value = "/activetasks/{processInstanceId}", method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public List<TaskInfo> getActiveTasksByProcessInstanceId(@PathVariable String processInstanceId) {
        return offboardService.getActiveTasksByProcessInstanceId(processInstanceId);
    }

    @ResponseStatus(value = HttpStatus.OK)
    @RequestMapping(value = "/submit/{taskId}", method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public String submitTask(@PathVariable String taskId) {
        Task task = offboardService.submitTask(taskId);
        return task == null ? "Invalid task" : "Submitted Task: " + taskId;
    }

    @ResponseStatus(value = HttpStatus.OK)
    @RequestMapping(value = "/submit/{taskId}/{approverType}", method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public String submitTaskToApprover(@PathVariable String taskId, @PathVariable String approverType) {
        Task task = offboardService.submitTaskToApprover(taskId, approverType);
        return task == null ? "Invalid task" : "Submitted Task: " + taskId;
    }

    @ResponseStatus(value = HttpStatus.OK)
    @RequestMapping(value = {"/approveTask/{processId}/{candidateGroup}/{isMakerRequired}"}, method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public String approveTaskByProcessId(@PathVariable String processId, @PathVariable String candidateGroup, @PathVariable boolean isMakerRequired) {
       Task task = offboardService.approveTaskByProcessId(processId, candidateGroup, isMakerRequired);
       String info;
       if (task != null) {
           info = "Completed: " + processId + " taskId: " + task.getId() + " task: " + task.getName();
       } else {
           info = "No task found for: " + processId + " and candidate group: " + candidateGroup;
       }
        return info;
    }


    @ResponseStatus(value = HttpStatus.OK)
    @RequestMapping(value = {"/approve/{processId}", "/approve/{processId}/{isApproved}"}, method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public String approveProcess(@PathVariable String processId, @PathVariable Optional<Boolean> isApproved) {
        Task task = taskService.createTaskQuery()
                .processInstanceId(processId)
                .taskCandidateGroup("parent")
                .singleResult();
        Map<String, Object> taskVariables = new HashMap<>();
        taskVariables.put("parentApproved", isApproved.orElse(true));
//        runtimeService.setVariable(processId, "parentApproved", isApproved.orElse(true));
        taskService.complete(task.getId(), taskVariables);
        String info = "Completed: " + processId + " task: " + task.getName() + " " + isApproved.orElse(true);
        System.out.println(info);
        return info;
    }

    @ResponseStatus(value = HttpStatus.OK)
    @RequestMapping(value = "/setincrement/{increment}", method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ApplicationState setIncrement(@PathVariable int increment) {
        ApplicationConstant.INCREMENT = increment;
        return new ApplicationState(ApplicationConstant.INCREMENT, ApplicationConstant.money);
    }

    @ResponseStatus(value = HttpStatus.OK)
    @RequestMapping(value = "/deleteprocess/{processInstanceId}", method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public List<TaskInfo> deleteProcess(@PathVariable String processInstanceId) {
        offboardService.deleteProcess(processInstanceId);
        return offboardService.getActiveTasksInfo();
    }


}