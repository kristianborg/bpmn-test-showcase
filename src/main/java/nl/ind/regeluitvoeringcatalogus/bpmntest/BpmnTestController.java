package nl.ind.regeluitvoeringcatalogus.bpmntest;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequiredArgsConstructor
@RestController
public class BpmnTestController {

    private final BpmnTestService bpmnTestService;

    @GetMapping("/bpmntest/bepaalDagverloop")
    public ResponseEntity<String> testBepaalDagVerloop(@RequestParam int leeftijd) {
        try {
            bpmnTestService.executeBepaalDagverloop(leeftijd,
                    List.of("startBepaalDagverloop_trigger", "bepaalLeeftijd", "bepaalLeeftijd_trigger", "school"));
            return ResponseEntity.ok("OK");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Test failed with message: " + e.getMessage());
        }
    }
}
