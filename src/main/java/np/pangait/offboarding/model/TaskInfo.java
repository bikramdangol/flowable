package np.pangait.offboarding.model;

import java.util.Date;
import java.util.List;

public record TaskInfo(String taskName,
                       String taskId,
                       String processId,
                       List<String> candidateGroups,
                       Date createTime) {
}
