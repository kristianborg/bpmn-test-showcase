# BPMN Test

### Voorbeeld BPMN model
Onderstaand voorbeeld model wordt gebruikt in de rest van deze uitleg en noemen we het *bron-model*.
In dit model wordt het dagverloop (school of werk) bepaald op basis van leeftijd.
![bepaalDagVerloop](bepaalDagVerloop.svg)


### Testbestand
Om een bpmn-model te testen is een bpmn test-bestand nodig. Deze is als volgt opgebouwd:
- Een testbestand bevat 0 of meer testpaden.
- Elk testpad bevat 0 of meer testscenario's
- Elk testscenario bevat 0 of meer input-parameters voor de diverse event's

##### Testpad
Soms kan een bpmn-model, afhankelijk van de waarde van de inputs, via verschillende routes doorlopen worden.
Een enkele route, met alle events die in die route doorlopen worden noemen we een testpad.
In het voorbeeld model hierboven kan het process via 2 routes doorlopen worden wat resulteert in de volgende 2 testpaden:
- startBepaalDagverloop, bepaalLeeftijd, school
- startBepaalDagverloop, bepaalLeeftijd, werk

##### Testscenario
Een testscenario controleert of voor de opgegeven set aan input-parameters inderdaad het bijbehorende testpad doorlopen wordt.
In het het voorbeeld hierboven kan werk-route bijvoorbeeld doorlopen worden als leeftijd=17, maar ook als leeftijd=18.

### Gespiegeld model

##### Opbouw
Om de tests uit te voeren wordt voor elk test-pad een zogenaamd gespiegeld model gemaakt van het te testen bronmmodel.
In dit gespiegelde model krijgt elk event uit het testpad een gespiegelde tegenhanger:
- als het bron-model een event stuurt (bijvoorbeld via een `endEvent` of een `intermediateThrowEvent`) krijgt het gespiegelde model een `intermediateCatchEvent` wat dit event verwacht.
- als het bron-model een event verwacht (bijvoorbeeld bij een `startEvent` of een `intermediateCatchEvent`) dan krijgt het gespiegelde model een `intermediateThrowEvent` dat dit event stuurt.
- Merk op dat een `task` zowel een event stuurt als een event ontvangt. In het gespiegelde model zal dit dus resulteren in een `intermediateCatchEvent` gevolg door een `intermediateThrowEvent`.

##### Processgegevens
Om te zorgen dat het gespiegelde model bij elk uitgaand event de juiste processgegevens stuurt zijn de events in het gespiegelde model als volgt opgebouwd:
- het `startEvent` krijgt input parameters van de gecombineerde payload van alle events
- elke `intermediateThrowEvent` krijgt output parameters voor alle corresponderende input-paramters van het gespiegde catchEvent

Op deze manier kan alle test-data van een test-case in 1 keer op het gespiegelde process gezet worden als deze wordt gestart met het startEvent.
Vervolgens sturen de throwEvents die daarna komen de juiste subset van deze data naar hun tegenhangende catch event.

##### Voorbeeld
In het geval van de "werk" route uit het voorbeeld-model ziet he gespiegelde model er als volgt uit:

![bepaalDagverloopEnTest](bepaalDagverloopEnTest.svg)

Het gespiegelde model bestaat uit de volgende elementen:
- een `startEvent` om het gespiegelde model te starten.
  - Deze bevat als input-parameter "*leeftijd*"
- een `intermediateThrowEvent` wat een "*startBepaalDagVerloop_trigger*" event stuurt; dit is exact het event wat het bron-model nodig heeft om het proces te starten
- een `intermediateCatchEvent` wat een "*bepaalLeeftijd*" event verwacht; dit is exact het event wat het bron-model stuurt als het bij de bepaal-leeftijd-task is aanbelandt
- een `intermediateThrowEvent` wat een "*bepaalLeeftijd_trigger*" event stuurt; dit is exact het evente wat het bron-model verwacht om verder te gaan na de bepaal-leeftijd-task.
  - Deze bevat als output-paramter "*leeftijd*"
- een `intermediateCatchEvent` wat een "*werk*" event verwacht; dit is exact het event wat de bron-model verstuurt als het bij het werk-end-event aankomt
- een `endEvent` om het gespiegelde model te beeindigen

##### Test uitvoering
De uitvoering van een test-scenario gaat als volgt:
- Het bron-model en het gespiegelde model worden gedeployed in flowable
- Het test-scenario start door het `startEvent` van het gespiegelde model aan te roepen wat een process in het gespiegelde model start.
  - De payload bevat de alle process-gegevens uit het test-scenario.
- Het gespiegelde model zal vervolgens een `startEvent` van het bron-model aanroepen, wat een proces in het bron model start.
- Vervolgens zullen bron-process en gespiegeld process om en om elkaars events aanroepen net zolang tot beide processen volledig doorlopen zijn.
  - De payload bevate eventuele process-gegevens uit het test-scenario die horen bij het specifieke event.
- De test is geslaagd als aan na afloop:
  1. De processen van zowel het bronmodel als het gespeigdelde model zijn afgerond.
  2. De events die door flowable verstuurd zijn komen exact overeen met de event die horen bij het te teten testpad.