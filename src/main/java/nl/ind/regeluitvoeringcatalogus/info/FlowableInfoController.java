package nl.ind.regeluitvoeringcatalogus.info;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RequiredArgsConstructor
@RestController
@RequestMapping(value = "/flowable", produces = APPLICATION_JSON_VALUE)
public class FlowableInfoController {

    private final FlowableInfoService flowableService;

    @GetMapping("/info")
    public ResponseEntity<FlowableInfoService.ProcessDetails> getFlowableInfo() {
        return ResponseEntity.ok(flowableService.getProcessDetails());
    }
}
