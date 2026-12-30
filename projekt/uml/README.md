# Diagramy UML projektu

Tu trafiają diagramy projektowe jako pliki PlantUML (`.puml`) — tekstowo, bez eksportowania do PNG/SVG.

Zobacz sekcję **Projekt** w głównym [README](../../README.md) repozytorium — tam jest pełny opis konwencji, narzędzi i rekomendowanej kolejności diagramów.

Przykładowe nazewnictwo:

```
01-przypadki-uzycia.puml
02-sekwencja-<nazwa-przypadku-uzycia>.puml
03-diagram-klas.puml
04-diagram-obiektow.puml   (opcjonalnie)
```

## Spis diagramów (Symulator Śluzy Wodnej)

| Plik | Co pokazuje |
|---|---|
| `01-przypadki-uzycia.puml` | aktorzy (Operator, Kapitan statku, Zegar symulacji) i przypadki użycia |
| `02-sekwencja-przybycie-statku.puml` | zgłoszenie statku do kolejki (generator lub polecenie operatora), sprawdzenie szerokości |
| `02-sekwencja-krok-symulacji.puml` | jeden takt w wątku symulacji: nowe statki, wybór kierunku, faza śluzy, powiadomienia słuchaczy |
| `02-sekwencja-przeplyniecie-statku.puml` | pełny cykl śluzy dla jednego kierunku (UP) |
| `02-sekwencja-zapis-i-odczyt-stanu.puml` | zapis i odczyt stanu przez `ObjectOutputStream` (do uzgodnienia ze `SimulationStorage`) |
| `03-diagram-klas.puml` | klasy modelu (`model.ship`, `model.lock`, `model.sim`, `stats`) |
| `03-diagram-klas-mvc.puml` | podział na `model`, `view`, `controller`, `storage`, `app` |
| `04-diagram-obiektow.puml` | migawka obiektów w pamięci po takcie 42 |
| `05-diagram-stanow-sluzy.puml` | fazy pracy śluzy (`LockPhase`) |
| `06-diagram-stanow-bramy.puml` | stany bramy i reguły bezpieczeństwa R1–R4 (pilnowane kolejnością faz i testami) |

## Planowane rozszerzenia

Diagramy w katalogu `planowane/` opisują funkcje, których jeszcze nie ma w kodzie.

| Plik | Co pokazuje |
|---|---|
| `planowane/02-sekwencja-awaryjne-zatrzymanie.puml` | awaryjne zatrzymanie (operator / naruszenie reguły), stan `HALTED` i wznowienie; wymaga `Lock.halt/resume` i klasy `SafetyRules` |

## Zgodność z zasadami projektu

| Zasada z zajęć | Jak jest spełniona |
|---|---|
| MVC, wymienialny widok | `model` nie zna `view` ani `controller`; widok dostaje niezmienną `SimulationSnapshot` (record) oraz zdarzenia przez interfejs `LockListener` |
| private + gettery | wszystkie atrybuty `private`, dostęp przez gettery |
| klient–dostawca, Factory | `ShipFactory` (konstruktory statków pakietowe); klient widzi model przez fasadę `Simulation` i `SimulationSnapshot`; `CommandFactory` po stronie kontrolera |
| podział na pakiety | `model.ship`, `model.lock`, `model.sim`, `stats`, `view`, `controller`, `storage`, `app` |
| nazwy | klasy UpperCamelCase; pakiety, zmienne i metody małymi literami (camelCase); nazwy znaczące |
| testy JUnit | klasy modelu: `Gate`, `Chamber`, `AbstractShip`, `ShipQueue`, `ShipFactory`, `Direction`, `AlternatingPolicy`, `Lock` (cykl, wsiadanie, reguły R1–R3, słuchacze), `Statistics`, `Simulation`, `SimulationRunner`, `SimulationSnapshot`, `RandomArrivalGenerator` (stałe ziarno); widok `ConsoleView`; `CommandFactory`, `SimulationController` |
| wzorce projektowe | Strategy (`DirectionPolicy`, `ArrivalGenerator`), Observer (`LockListener`), Factory (`ShipFactory`), Template Method (`AbstractShip`), MVC, Command (`Command`) i `CommandFactory` po stronie kontrolera. `LockPhase` to maszyna stanów: enum faz z `switch` w `Lock.advance()` (nie wzorzec State) |
| diagram klas i obiektów, min. 4 klasy | `03-diagram-klas.puml`, `03-diagram-klas-mvc.puml`, `04-diagram-obiektow.puml` |
| więcej interfejsów | `Ship`, `LockListener`, `DirectionPolicy`, `ArrivalGenerator`, oraz `Serializable`, `Runnable`, `SimulationView`, `Command` |
| GUI nieobowiązkowe | okno JavaFX (`WindowView`, `ControlPanel`) oraz widok konsolowy (`ConsoleView`) z poleceniami z linii komend (argument `console`) |
| I/O | model jest `Serializable`; `SimulationStorage`: zapis i odczyt stanu przez `ObjectOutputStream` / `ObjectInputStream` (planowane) |
| wątki i synchronizacja | wątek symulacji (`SimulationRunner`, `volatile running/paused`) i wątek konsoli; `synchronized` w `Simulation` i `Statistics` |
| kolekcje | `List` (kolejki, komora, słuchacze) |
| terminy | deklaracja 15.12.2026, oddanie 27.01.2027 (wg README repozytorium) |