package nl.ind.regeluitvoeringcatalogus.flowable;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.flowable.bpmn.converter.BpmnXMLConverter;
import org.flowable.bpmn.model.BpmnModel;
import org.flowable.common.engine.impl.util.io.StringStreamSource;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.eventregistry.api.EventRepositoryService;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.util.List;

import static nl.ind.regeluitvoeringcatalogus.Constants.AGGREGATE_ID;

@Slf4j
@Service
@RequiredArgsConstructor
public class FlowableService {

    private final RepositoryService repositoryService;
    private final EventRepositoryService eventRepositoryService;
    private final HistoryService historyService;

    public String deployBpmn(String name, String content) {
        log.debug("Deploying bpmn process{} : {}", name, content);
        BpmnModel bpmnModel = new BpmnXMLConverter().convertToBpmnModel(new StringStreamSource(content), true, false);
        return repositoryService
                .createDeployment()
                .name("Deployment of process " + name)
                .addBpmnModel(name + ".bpmn20.xml", bpmnModel)
                .deploy()
                .getId();
    }

    public String deployEvent(String eventName, String eventContent) {
        log.debug("Deploying eventName{} : {}", eventName, eventContent);
        return eventRepositoryService
                .createDeployment()
                .name("Deployment of " + eventName)
                .addInputStream(eventName + ".event", new ByteArrayInputStream(eventContent.getBytes()))
                .deploy()
                .getId();
    }

    public void removeBpmnDeployment(String deploymentId) {
        if (deploymentId != null) {
            repositoryService.deleteDeployment(deploymentId, true);
        }
    }

    public void removeEventDeployment(String eventDeploymentId) {
        if (eventDeploymentId != null) {
            eventRepositoryService.deleteDeployment(eventDeploymentId);
        }
    }

    public boolean isProcessCompleted(String processName, String aggregateId) {
        return !findCompletedHistoricProcessInstance(processName, aggregateId).isEmpty();
    }

    public List<HistoricProcessInstance> findCompletedHistoricProcessInstance(String processName, String aggregateId) {
        return historyService
                .createHistoricProcessInstanceQuery()
                .includeProcessVariables()
                .list()
                .stream()
                .filter(instance -> aggregateId.equals(instance.getProcessVariables().get(AGGREGATE_ID)))
                .filter(instance -> processName.equals(instance.getProcessDefinitionName()))
                .filter(instance -> instance.getEndTime() != null)
                .toList();
    }
}
