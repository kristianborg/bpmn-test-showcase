package nl.ind.regeluitvoeringcatalogus.flowable;

import org.flowable.eventregistry.api.EventRegistryEvent;
import org.flowable.eventregistry.api.EventRegistryEventConsumer;
import org.flowable.eventregistry.api.EventRegistryProcessingInfo;
import org.flowable.eventregistry.api.runtime.EventPayloadInstance;
import org.flowable.eventregistry.impl.runtime.EventInstanceImpl;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import static nl.ind.regeluitvoeringcatalogus.Constants.AGGREGATE_ID;

@Service
public class FlowableEventConsumer implements EventRegistryEventConsumer {

    private final Map<String, List<String>> aggrageIdToReceivedEventsMap = new ConcurrentHashMap<>();

    @Override
    public EventRegistryProcessingInfo eventReceived(EventRegistryEvent event) {
        String eventName = event.getType();
        extractAggregateId(event).ifPresent(aggregateId -> {
            aggrageIdToReceivedEventsMap.putIfAbsent(aggregateId, new ArrayList<>());
            aggrageIdToReceivedEventsMap.get(aggregateId).add(eventName);
        });

        return null;
    }

    public List<String> getEventsForAggregateId(String aggregateId) {
        return aggrageIdToReceivedEventsMap.getOrDefault(aggregateId, new ArrayList<>());
    }

    public void clearForAggregateId(String aggregateId) {
        aggrageIdToReceivedEventsMap.remove(aggregateId);
    }

    private Optional<String> extractAggregateId(EventRegistryEvent eventRegistryEvent) {
        Optional<String> result = Optional.empty();
        if (eventRegistryEvent.getEventObject() instanceof EventInstanceImpl eventInstance) {
            result = eventInstance
                    .getPayloadInstances()
                    .stream()
                    .filter(payloadInstance -> AGGREGATE_ID.equals(payloadInstance.getDefinitionName()))
                    .map(EventPayloadInstance::getValue)
                    .filter(String.class::isInstance)
                    .map(String.class::cast)
                    .findFirst();
        }
        return result;
    }

    @Override
    public String getConsumerKey() {
        return "BpmnTestEditorEventConsumer";
    }
}
