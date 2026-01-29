package nl.ind.regeluitvoeringcatalogus.bpmntest;

import nl.ind.regeluitvoeringcatalogus.flowable.FlowableEventConsumer;
import nl.ind.regeluitvoeringcatalogus.flowable.FlowableEventProducer;
import nl.ind.regeluitvoeringcatalogus.flowable.FlowableService;
import org.flowable.engine.HistoryService;
import org.flowable.engine.ProcessEngine;
import org.flowable.engine.RepositoryService;
import org.flowable.engine.test.FlowableTest;
import org.flowable.eventregistry.api.EventRegistry;
import org.flowable.eventregistry.api.EventRepositoryService;
import org.flowable.eventregistry.impl.EventRegistryEngine;
import org.flowable.eventregistry.impl.EventRegistryEngines;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@FlowableTest
public class BpmnTest {

    private BpmnTestService bpmnTestService;

    @BeforeEach
    public void setUp(ProcessEngine processEngine) {
        EventRegistryEngine eventRegistryEngine = EventRegistryEngines.getDefaultEventRegistryEngine();

        RepositoryService repositoryService = processEngine.getRepositoryService();
        EventRepositoryService eventRepositoryService = eventRegistryEngine.getEventRepositoryService();
        EventRegistry eventRegistry = eventRegistryEngine.getEventRegistry();
        HistoryService historyService = processEngine.getHistoryService();

        FlowableService flowableService = new FlowableService(repositoryService, eventRepositoryService, historyService);
        FlowableEventProducer flowableEventProducer = new FlowableEventProducer(eventRegistry, eventRepositoryService);
        FlowableEventConsumer flowableEventConsumer = new FlowableEventConsumer();
        bpmnTestService = new BpmnTestService(flowableService, flowableEventProducer, flowableEventConsumer);

        eventRegistry.registerEventRegistryEventConsumer(flowableEventConsumer);
    }

    @Test
    void testSchool() {
        bpmnTestService.executeBepaalDagverloop(17, List.of("startBepaalDagverloop_trigger", "bepaalLeeftijd", "bepaalLeeftijd_trigger", "school"));
    }

    @Test
    void testSchoolFails() {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> bpmnTestService.executeBepaalDagverloop(18,
                List.of("startBepaalDagverloop_trigger", "bepaalLeeftijd", "bepaalLeeftijd_trigger", "school")));
        assertEquals(
                "bpmn test is gefaald. Verwachte events: [startBepaalDagverloop_trigger, bepaalLeeftijd, bepaalLeeftijd_trigger, school]; Maar dit " +
                        "was: [startBepaalDagverloop_trigger, bepaalLeeftijd, bepaalLeeftijd_trigger, werk]",
                exception.getMessage());
    }
}
