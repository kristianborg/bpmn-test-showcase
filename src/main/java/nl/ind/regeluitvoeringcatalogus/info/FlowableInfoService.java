package nl.ind.regeluitvoeringcatalogus.info;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.repository.ProcessDefinition;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.eventsubscription.api.EventSubscription;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class FlowableInfoService {

    private final RepositoryService repositoryService;
    private final RuntimeService runtimeService;

    public ProcessDetails getProcessDetails() {
        ProcessDetails result = new ProcessDetails();

        List<ProcessDefinition> processDefinitions = repositoryService.createProcessDefinitionQuery().list();
        result.setNumProcessDefinitions(processDefinitions.size());
        result.setProcessNames(processDefinitions.stream().map(ProcessDefinition::getName).toList());

        List<ProcessInstance> activeProcessInstances = runtimeService.createProcessInstanceQuery().includeProcessVariables().active().list();
        result.setNumActiveProcesses(activeProcessInstances.size());
        result.setActiveProcesses(activeProcessInstances
                .stream()
                .map(p -> new FlowableProcess(p.getProcessInstanceId(), p.getProcessDefinitionName(), p.getProcessVariables()))
                .toList());

        List<EventSubscription> eventSubscriptions = runtimeService.createEventSubscriptionQuery().list();
        result.setEventSubscriptionTypes(eventSubscriptions.stream().map(EventSubscription::getEventType).toList());

        return result;
    }

    @Data
    @AllArgsConstructor
    static public class FlowableProcess {
        private String processInstanceId;
        private String name;
        private Map<String, Object> processVariables;
    }

    @Data
    static public class ProcessDetails {
        private long numProcessDefinitions;
        private long numActiveProcesses;
        private List<FlowableProcess> activeProcesses;
        private List<String> processNames;
        private List<String> eventSubscriptionTypes;
    }
}
