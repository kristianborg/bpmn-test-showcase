### Uitleg code
De relevante code wordt uitgevoerd in `BpmnTestService.executeBepaalDagverloop()`. Hierin gebeurt het volgende:
- Het model `bepaalDagverloop.bpmn`, het gespiegelde model `bepaalDagverloop_m.bpmn` en alle benodigde events worden gedeployed in flowable.
- Merk op dat het gespiegelde model is gebouwd voor het testpad "school" (dus niet voor het testpad "werk")
- het start-event wat het proces in `bepaalDagverloop_m.bpmn` initeert wordt naar flowable gestuurt de gekozen leeftijd als payload
- Het resultaart wordt gecontroleerd:
  - Check of zowel process `bepaalDagverloop` als process `bepaalDagverloop_m` zijn afgerond
  - Check of de geproduceerde events exact overeenkomen met de "school" route door het process
- verwijder alle gedeployde modellen en events 

Note: Voor een gedetailleerde uitleg van het test-process en de gespiegelde modellen, zie [README_BACKGROUND.md](README_BACKGROUND.md)

### Uitvoeren van de bpmn-test

##### Via een draaiende applicatie
Start de main methode in `BpmnTestApplication.java` (dit werkt out-of-the-box in IntelliJ; geen idee hoe dat zit in eclipse )

Bezoek een van de volgende urls:
- Voor een slagende test: `http://localhost:9999/bpmntest/bepaalDagverloop?leeftijd=17`
- Voor een falende test: `http://localhost:9999/bpmntest/bepaalDagverloop?leeftijd=18`

##### Via unit test
De bpmn-test code kan ook uitgevoerd worden via unittest `BpmnTest.java`
