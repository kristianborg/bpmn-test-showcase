package nl.ind.regeluitvoeringcatalogus.flowable;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.flowable.eventregistry.api.EventRegistry;
import org.flowable.eventregistry.api.EventRepositoryService;
import org.flowable.eventregistry.api.runtime.EventPayloadInstance;
import org.flowable.eventregistry.impl.runtime.EventInstanceImpl;
import org.flowable.eventregistry.impl.runtime.EventPayloadInstanceImpl;
import org.flowable.eventregistry.model.EventModel;
import org.flowable.eventregistry.model.EventPayload;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@RequiredArgsConstructor
@Component
public class FlowableEventProducer {

    private final EventRegistry eventRegistry;
    private final EventRepositoryService eventRepositoryService;

    @Transactional // Transactional to ensure all flowable database-updates are done in a single transaction
    public void sendEvent(String eventType, Map<String, Object> payload) {
        EventModel eventModel = eventRepositoryService.getEventModelByKey(eventType);
        List<EventPayloadInstance> eventPayloadInstances = new ArrayList<>();
        for (var entry : payload.entrySet()) {
            EventPayload eventPayload = eventModel.getPayload(entry.getKey());
            eventPayloadInstances.add(new EventPayloadInstanceImpl(eventPayload, entry.getValue()));
        }
        EventInstanceImpl eventInstance = new EventInstanceImpl(eventModel.getKey(), eventPayloadInstances);
        log.debug("sending eventType {} with payload {}", eventType, payload);
        eventRegistry.sendSystemEventOutbound(eventInstance);
        log.debug("sending eventType {} with payload {} done", eventType, payload);
    }
}
