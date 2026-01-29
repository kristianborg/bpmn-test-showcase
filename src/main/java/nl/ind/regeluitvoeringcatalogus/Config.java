package nl.ind.regeluitvoeringcatalogus;

import lombok.RequiredArgsConstructor;
import nl.ind.regeluitvoeringcatalogus.flowable.EventExecutionListener;
import nl.ind.regeluitvoeringcatalogus.flowable.FlowableEventConsumer;
import org.flowable.eventregistry.api.EventRegistry;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;

import static nl.ind.regeluitvoeringcatalogus.Constants.EVENT_EXECUTION_LISTENER_BEAN_NAME;

@Configuration
@RequiredArgsConstructor
public class Config {

    private final EventRegistry eventRegistry;
    private final ApplicationContext applicationContext;

    @Bean(EVENT_EXECUTION_LISTENER_BEAN_NAME)
    public EventExecutionListener getEventExecutionListener() {
        return new EventExecutionListener();
    }

    @EventListener(ApplicationReadyEvent.class)
    public void initFlowable() {
        // We get the FlowableEventConsumer and Consumer from the applicationContext to allow applications
        // to define their own implementations to be used here.
        FlowableEventConsumer consumer = applicationContext.getBean(FlowableEventConsumer.class);
        eventRegistry.registerEventRegistryEventConsumer(consumer);
    }

}
