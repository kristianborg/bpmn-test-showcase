package nl.ind.regeluitvoeringcatalogus.flowable;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.flowable.common.engine.api.FlowableException;
import org.flowable.common.engine.api.delegate.Expression;
import org.flowable.common.engine.impl.interceptor.CommandContext;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.ExecutionListener;
import org.flowable.engine.impl.util.CommandContextUtil;
import org.flowable.eventregistry.api.EventRegistry;
import org.flowable.eventregistry.api.EventRepositoryService;
import org.flowable.eventregistry.api.runtime.EventPayloadInstance;
import org.flowable.eventregistry.impl.runtime.EventInstanceImpl;
import org.flowable.eventregistry.impl.runtime.EventPayloadInstanceImpl;
import org.flowable.eventregistry.model.EventModel;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

import static nl.ind.regeluitvoeringcatalogus.Constants.AGGREGATE_ID;
import static org.springframework.beans.factory.config.BeanDefinition.SCOPE_PROTOTYPE;

@Slf4j
@Component
@Scope(SCOPE_PROTOTYPE)
@NoArgsConstructor
@AllArgsConstructor
public class EventExecutionListener implements ExecutionListener {

    private Expression eventType;

    @Override
    public void notify(DelegateExecution execution) {
        if (eventType == null) {
            throw new FlowableException("No eventType configured for " + execution);
        }
        String eventTypeString = eventType.getValue(execution).toString();

        if (!execution.hasVariable(AGGREGATE_ID)) {
            throw new FlowableException("No aggregateId configured for " + execution);
        }
        String aggregateId = execution.getVariable(AGGREGATE_ID).toString();

        CommandContext commandContext = CommandContextUtil.getCommandContext();
        EventRegistry eventRegistry = CommandContextUtil.getEventRegistry(commandContext);

        EventModel eventModel = getEventModel(commandContext, eventTypeString);

        List<EventPayloadInstance> eventPayloadInstances = createEventPayloadInstances(eventModel, execution);
        EventInstanceImpl eventInstance = new EventInstanceImpl(eventModel.getKey(), eventPayloadInstances);
        log.debug("sending eventType {} for aggregateId {}", eventTypeString, aggregateId);
        eventRegistry.sendSystemEventOutbound(eventInstance);
    }

    private EventModel getEventModel(CommandContext commandContext, String eventType) {
        EventRepositoryService eventRepositoryService = CommandContextUtil.getEventRepositoryService(commandContext);
        return eventRepositoryService.getEventModelByKey(eventType);
    }

    private List<EventPayloadInstance> createEventPayloadInstances(EventModel eventModel, DelegateExecution execution) {
        return eventModel
                .getPayload()
                .stream()
                .filter(payload -> execution.hasVariable(payload.getName()))
                .map(payload -> new EventPayloadInstanceImpl(payload, execution.getVariable(payload.getName())))
                .map(EventPayloadInstance.class::cast)
                .toList();
    }
}
