package np.pangait.offboarding.service;

import np.pangait.offboarding.model.TaskInfo;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.identitylink.api.IdentityLink;
import org.flowable.identitylink.api.IdentityLinkType;
import org.flowable.task.api.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class OffboardService {

    @Autowired
    private RuntimeService runtimeService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private HistoryService historyService;

    public ProcessInstance initiateProcessAndSubmit(String processDefKey, String approveType) {
        Map<String, Object> variables = new HashMap<String, Object>();
        variables.put("applicant", "bikram");
        System.out.println("new code 2");
        ProcessInstance processInstance = runtimeService.startProcessInstanceByKey(processDefKey, variables);
        System.out.println("process instance id: " + processInstance.getProcessInstanceId());
        System.out.println("process id: " + processInstance.getId());
        Task task = taskService.createTaskQuery()
                .processInstanceId(processInstance.getId())
                .taskCandidateGroup("OFFBOARD_INITIATOR")
                .singleResult();
        if (task != null) {
            submitTaskToApprover(task.getId(), approveType);
        }

        return processInstance;

    }

    public List<TaskInfo> getActiveTasksInfo() {
        // 1. Get all active tasks
        List<Task> activeTasks = taskService.createTaskQuery()
                .active()
                .list();
        List<TaskInfo> taskInfoList = getTaskInfos(activeTasks);
        return taskInfoList;
    }

    @NonNull
    private List<TaskInfo> getTaskInfos(List<Task> activeTasks) {
        List<TaskInfo> taskInfoList = new ArrayList<>();

        for (Task task : activeTasks) {
            // 2. Retrieve identity links for each specific task
            List<IdentityLink> identityLinks = taskService.getIdentityLinksForTask(task.getId());

            // 3. Filter for 'candidate' type and extract group IDs
            List<String> candidateGroups = identityLinks.stream()
                    .filter(link -> IdentityLinkType.CANDIDATE.equals(link.getType()))
                    .map(IdentityLink::getGroupId)
                    .filter(Objects::nonNull)
                    .toList();
            taskInfoList.add(new TaskInfo(task.getName(), task.getId(), task.getProcessInstanceId(), candidateGroups, task.getCreateTime()));


            System.out.println("Active Task: " + task.getName() +
                    " | TaskId: " + task.getId() +
                    " | processId: " + task.getProcessInstanceId() +
                    " | Groups: " + candidateGroups +
                    " | Create Time: " + task.getCreateTime());

        }

        taskInfoList.sort(Comparator.comparing(TaskInfo::createTime).reversed());
        return taskInfoList;
    }

    public Task submitTask(String taskId) {
        Task task = taskService.createTaskQuery().taskId(taskId).singleResult();
        if (task != null) {
            Map<String, Object> taskVariables = new HashMap<String, Object>();
            taskVariables.put("previousTask", task.getTaskDefinitionKey());
            taskService.complete(task.getId(), taskVariables);
        }
        return task;
    }

    public Task submitTaskToApprover(String taskId, String approverType) {
        System.out.println("About to submit task: " + taskId + " with " + approverType);
        Task task = taskService.createTaskQuery().taskId(taskId).singleResult();
        if (task != null) {
            Map<String, Object> taskVariables = new HashMap<String, Object>();
            taskVariables.put("previousTask", task.getTaskDefinitionKey());
            taskVariables.put("isCollateralEligible", "collateral".equalsIgnoreCase(approverType));
            taskVariables.put("isMarginEligible", "margin".equalsIgnoreCase(approverType));
            taskVariables.put("isMakerRequired", "makerRequired".equalsIgnoreCase(approverType));
            taskService.complete(task.getId(), taskVariables);
        }
        return task;
    }

    public Task approveTaskByProcessId(String processId, String candidateGroup, boolean isMakerRequired) {

        Task task = taskService.createTaskQuery()
                .processInstanceId(processId)
                .taskCandidateGroup(candidateGroup)
                .singleResult();
        if (task != null) {
            Map<String, Object> taskVariables = new HashMap<>();
            taskVariables.put("previousTask", task.getTaskDefinitionKey());
            taskVariables.put("isMakerRequired", isMakerRequired);
            taskService.complete(task.getId(), taskVariables);
            String info = "Completed: " + processId + " taskId: " + task.getId() + " task: " + task.getName();
            System.out.println(info);
        }
        return task;
    }

    public void deleteProcess(String processInstanceId) {
        runtimeService.deleteProcessInstance(processInstanceId, "Reason for deletion");
    }

    public List<TaskInfo> getActiveTasksByProcessInstanceId(String processInstanceId) {
        List<Task> tasks = taskService.createTaskQuery()
                .processInstanceId(processInstanceId)
                .active() // Ensures you only get tasks that haven't been completed
                .list();

        return getTaskInfos(tasks);
    }
}
