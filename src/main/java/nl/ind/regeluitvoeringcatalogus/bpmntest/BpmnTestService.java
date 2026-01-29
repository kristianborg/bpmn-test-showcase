package nl.ind.regeluitvoeringcatalogus.bpmntest;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import nl.ind.regeluitvoeringcatalogus.flowable.FlowableEventConsumer;
import nl.ind.regeluitvoeringcatalogus.flowable.FlowableEventProducer;
import nl.ind.regeluitvoeringcatalogus.flowable.FlowableService;
import org.springframework.stereotype.Service;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static nl.ind.regeluitvoeringcatalogus.Constants.AGGREGATE_ID;
import static nl.ind.regeluitvoeringcatalogus.Constants.MIRROR_MODEL_POSTFIX;

@Service
@RequiredArgsConstructor
public class BpmnTestService {

    private static final String PROCESS_NAME = "bepaalDagverloop";
    private static final String PROCESS_BPMN = "bpmn/bepaalDagverloop.bpmn";

    private static final String MIRROR_PROCESS_NAME = "bepaalDagverloop_m";
    private static final String MIRROR_PROCESS_BPMN = "bpmn/bepaalDagverloop_m.bpmn";
    private static final String MIRROR_PROCESS_START_EVENT = "start_bepaalDagverloop_m";

    private final FlowableService flowableService;
    private final FlowableEventProducer flowableEventProducer;
    private final FlowableEventConsumer flowableEventConsumer;

    public void executeBepaalDagverloop(int leeftijd, List<String> expectedEvents) {

        String originalBpmn = readFileFromClasspath(PROCESS_BPMN);
        String mirrorBpmn = readFileFromClasspath(MIRROR_PROCESS_BPMN);
        Map<String, String> eventDefinitions = readEvents();

        String modelDeploymentId = null;
        String mirrorModelDeploymentId = null;
        List<String> eventDeploymentIds = new ArrayList<>();

        try {
            modelDeploymentId = flowableService.deployBpmn(PROCESS_NAME, originalBpmn);
            mirrorModelDeploymentId = flowableService.deployBpmn(MIRROR_PROCESS_NAME, mirrorBpmn);
            eventDeploymentIds = deployEvents(eventDefinitions);
            executeTestCase(expectedEvents, leeftijd);
        } finally {
            flowableService.removeBpmnDeployment(modelDeploymentId);
            flowableService.removeBpmnDeployment(mirrorModelDeploymentId);
            eventDeploymentIds.forEach(flowableService::removeEventDeployment);
        }
    }

    private void executeTestCase(List<String> testPathEvents, int leeftijd) {
        String aggregateId = Long.toHexString(System.nanoTime());
        Map<String, Object> payload = new HashMap<>();
        payload.put(AGGREGATE_ID, aggregateId);
        payload.put("leeftijd", leeftijd);
        flowableEventProducer.sendEvent(MIRROR_PROCESS_START_EVENT, payload);
        checkTestResult(aggregateId, testPathEvents);
    }

    private void checkTestResult(String aggregateId, List<String> expectedEvents) {
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Sleep failed", e);
        }
        boolean processDone = flowableService.isProcessCompleted(PROCESS_NAME, aggregateId);
        boolean mirrorProcessDone = flowableService.isProcessCompleted(MIRROR_PROCESS_NAME, aggregateId);
        boolean done = processDone && mirrorProcessDone;

        List<String> receivedRelevantEvents = flowableEventConsumer
                .getEventsForAggregateId(aggregateId).stream()
                .filter(event -> !event.endsWith(MIRROR_MODEL_POSTFIX))
                .toList();
        flowableEventConsumer.clearForAggregateId(aggregateId);

        if (!expectedEvents.equals(receivedRelevantEvents)) {
            throw new RuntimeException(
                    "bpmn test is gefaald. Verwachte events: %s; Maar dit was: %s".formatted(expectedEvents,
                            receivedRelevantEvents));
        } else if (!done) {
            // Note: this check is to be on the safe side, but I believe we can never reach this code.
            throw new RuntimeException("bpmn test is gefaald");
        }
    }

    private List<String> deployEvents(Map<String, String> events) {
        return events.entrySet().stream()
                     .map(entry -> flowableService.deployEvent(entry.getKey(), entry.getValue()))
                     .toList();
    }

    private Map<String, String> readEvents() {
        List<String> eventNames = List.of(
                "startBepaalDagverloop_trigger",
                "bepaalLeeftijd",
                "bepaalLeeftijd_trigger",
                "school",
                "werk",
                "start_bepaalDagverloop_m",
                "end_bepaalDagverloop_m"
        );
        Map<String, String> result = new HashMap<>();
        for (String eventName : eventNames) {
            result.put(eventName, readFileFromClasspath("events/%s.event".formatted(eventName)));
        }
        return result;
    }

    @SneakyThrows
    private static String readFileFromClasspath(String file) {
        URL uri = BpmnTestService.class.getClassLoader().getResource(file);
        return Files.readString(Path.of(uri.toURI()));
    }
}
