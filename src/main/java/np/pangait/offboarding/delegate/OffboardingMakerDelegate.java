package np.pangait.offboarding.delegate;

import static np.pangait.offboarding.constant.ApplicationConstant.INCREMENT;
import static np.pangait.offboarding.constant.ApplicationConstant.money;

import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;

import java.time.Instant;



public class OffboardingMakerDelegate implements JavaDelegate {

    @Override
    public void execute(DelegateExecution execution) {
        execution.removeVariable("parentApproved");
        System.out.println("----------**************--------------");
        System.out.println("Doing work at " + Instant.now());
        System.out.println("processId " + execution.getProcessInstanceId());
        System.out.println("process def id " + execution.getProcessDefinitionId());
        System.out.println("current activiti id " + execution.getCurrentActivityId());
        System.out.println("current execution id " + execution.getId());
        System.out.println("----------**************--------------");

        // Example stop condition
        Integer retryCount = (Integer) execution.getVariable("retryCount");
        if (retryCount == null) {
            retryCount = -1;
        }

        retryCount++;
        money += INCREMENT;
        execution.setVariable("retryCount", retryCount);
        System.out.println("retry: " + retryCount + " and money= " + money);

        if (money % 300 == 0) {
            System.out.println("balance clear");
            execution.setVariable("isBalanceClear", true);
        } else {
            System.out.println("Balance not clear");
            execution.setVariable("isBalanceClear", false);
        }

//        DelegateExecution e = execution;
//
//        while (e != null) {
//            System.out.println(
//                    "execId=" + e.getId() +
//                            " local=" + e.getVariableLocal("parentApproved")
//            );
//            e = e.getParent();
//        }
    }
}
