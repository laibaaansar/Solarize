# Modellering
## Use Case Diagram
#### Brukerhistorier:

Som bruker:
- ønsker jeg å legge til detaljer om taket mitt(areal, vinkel, retning), slik at jeg kan lese estimater tilpasset min sitasjon.
- ønsker jeg å se et estimat på hvor mye strøm solcellene mine kan produsere årlig, slik at jeg kan vurdere om innvesteringen er verdt det.
- ønsker jeg å lagre detaljer om flere tak, slik at jeg kan sammenligne potensiale ved de ulike
- ønsker jeg å ha tilgang til korte forklaringer, slik at jeg kan forstå hva de ulike tingene betyr
- ønsker jeg å vite omtrent hva jeg kan drive med forventet produksjon
- ønsker jeg å kunne tilbakestille data, slik at jeg har kontroll over hvilke informasjon som er lagret i appen.
- ønsker jeg å få beskjed hvis noe går galt med API-innhenting eller internett, slik at jeg forstå hvorfor jeg ikke får se data.
- ønsker jeg å kunne bruke appen i både mørk og lys modus

#### Fra brukerhistorie til use case diagram:
Use case diagram brukes for å se hvordan systemet og aktører forholder seg til hverandre. Det er en "beskrivelse" av hvordan systemet oppnår et mål av verdi for en aktør.

Aktør: Bruker

Mål: å registrere en bolig i appen

![use case diagram](docs/useCaseDiagram.drawio.png)



## Sekvens diagram

** Tekstlig beskrivelse**

- Navn: Søke etter adresse og vise plassering  
- Prebetingelser: Brukeren har tilgang til appen og kan søke etter adresser  
- Postbetingelser: Kartet er oppdatert med valgt adresse, eller feilmelding vises


 Hovedflyt:

1. Bruker skriver inn en adresse i søkefeltet.  
2. Systemet henter forslag basert på søketeksten fra en ekstern datakilde.  
3. Forslagene vises i appen.  
4. Brukeren velger en adresse fra forslagene.  
5. Systemet sender adressen til geokodingstjeneste.  
6. Systemet mottar et gyldig `GeocodingResult`.  
7. Systemet trekker ut koordinater og formatterer adressen.  
8. Kartet oppdateres og flytter visningen til valgt lokasjon.  
9. Appen viser den formatterte adressen og oppdatert kartutsnitt.



Alternativ flyt

 A1: Ingen resultater fra geokoding

- 6a. Geokodingstjenesten returnerer `null`.  
- 7a. Systemet oppdaterer tilstanden med en feilmelding: `"No results found"`.  
- 8a. Appen viser en feilmelding til brukeren.

A2: Feil i API-kall

- 6b. Geokodingstjenesten kaster en `Exception` (f.eks. nettverksfeil eller API-feil).  
- 7b. Feilen fanges og feilmelding genereres basert på unntaket.  
- 8b. Appen viser en feilmelding basert på feilkoden eller feilmeldingen.



```mermaid

sequenceDiagram
    participant User as Bruker
    participant UI as MapScreen
    participant VM as MapViewModel
    participant Repo as MapRepository
    participant DS as MapDataSource

    Note over User, DS: Sekvensflyt (del 1): Søke etter adresse

    User->>VM: fetchSuggestions(query: String)
    VM->>Repo: getSuggestions(query: String)
    Repo->>DS: getSearchSuggestions(query: String)
    DS-->>Repo: returnerer List<String>
    Repo-->>VM: returnerer forslagene
    VM-->>UI: oppdaterer suggestions-flow med List<String>

    Note over User, DS: Sekvensflyt (del 2): Bruker velger adresse

    User->>VM: searchAddress(address: String)
    VM->>Repo: searchAddress(address: String)
    Repo->>DS: geocodeAddress(address: String)

    DS-->>Repo: returnerer GeocodingResult
    Repo-->>VM: returnerer GeocodingResult
    Note right of VM: handleSearchSuccess(result)
    VM->>VM: ekstraherer lat/lon fra result
    VM->>VM: lager LatLng objekt
    VM->>VM: formaterer displayName
    VM->>VM: oppdaterer MapUiState med koordinater og adresse
    VM->>VM: moveToLocation(location)
    VM->>VM: updateMarker()
    VM-->>UI: MapUiState oppdatert (coordinates, address)

    alt Ingen resultater
        DS-->>Repo: returnerer null
        Repo-->>VM: returnerer null
        VM->>VM: oppdaterer MapUiState med SearchState.Error("No results found")
        VM-->>UI: searchState = Error
    else API-feil
        DS--X Repo: kaster Exception
        Repo--X VM: kaster Exception
        VM->>VM: oppdaterer MapUiState med SearchState.Error(e.message)
        VM-->>UI: searchState = Error
    end
````

## Aktivitetsdiagram

Navn: bruker registrerer bolig

Prebetingelser: bruker har navigert seg i appen tidligere

Postbetingelser: Systemer lagrer en boligobjekt

Hovedflyt:

1. Bruker åpner appen
2. Bruker blir henvist til map screen 
3. Bruker trykker på søkefelt
4. Bruker skriver adresse i søkefelt 
5. bruker trykker på søkeknapp
6. drawupsheet blir synlig for bruker med info felt
7. Bruker fyller ut bolig info 
8. bruker trykker lagre
9. Systemet viser loading skjerm
10. Systemet lagrer lokasjon i databasen som en bolig objekt 
11. Appen konfigurer grafene i bakgrunnen
12. Bolig lagt til meldingsvarsel kommer på skjermen 
13. Bruker blir navigert til vanlig mapscreen igjen

Alternativ flyt:

3.1 Bruker velger kart zoom funksjon til å navigere seg frem

3.2 Bruker skriver adresse i søkefelt 

3.3 bruker trykker på søkeknapp

3.4 Systemet navigerer bruker til steg 6

Alternativ flyt:

7.2 bruker trykker avbryt 

7.3 Systemet navigerer bruker til steg 13

Altrnativ flyt:

5.1 bruker skriver inn en ugyldig adresse 

5.2 bruker får opp feilmelding og blir navigert til steg 2
```mermaid

---
config:
  theme: redux
---
flowchart TD
    Start([Start])
    Start --> ÅpneApp["Bruker åpner appen"]
    ÅpneApp --> MapScreen["Bruker blir henvist til map screen"]
    MapScreen --> ValgSøk{"Trykker bruker
     søkefelt?"}

    ValgSøk -->|Ja| TrykkSøkefelt["Bruker trykker 
    på 
    søkefelt"]
    TrykkSøkefelt --> SkrivAdresse["Bruker skriver
     adresse"]
    SkrivAdresse --> TrykkSøk["Bruker trykker på søkeknapp"]
    TrykkSøk --> ValgAdresseGyldig{"Er adressen 
    gyldig?"}

    ValgAdresseGyldig -->|Ja| InfoSheet["Drawupsheet 
    blir 
    synlig"]
    InfoSheet --> FyllUtBolig["Bruker fyller ut boliginfo"]
    FyllUtBolig --> ValgLagreAvbryt{"Trykker bruker lagre eller avbryt?"}

    ValgLagreAvbryt -->|Lagre| LagreBolig["Bruker trykker lagre"]
    LagreBolig --> Loading["Systemet viser loading-skjerm"]
    Loading --> LagreTilDB["Systemet lagrer lokasjon i databasen"]
    LagreTilDB --> KonfigurerGrafer["App konfigurerer grafer i bakgrunnen"]
    KonfigurerGrafer --> VisVarsel["'Bolig lagt til'-varsel vises"]
    VisVarsel --> TilbakeMap["Bruker navigeres til mapscreen igjen"]
    TilbakeMap --> End([Slutt])

    %% Alternativflyt 3.x – bruker navigerer med kart
    ValgSøk -->|Nei| ZoomKart["Bruker zoomer 
    i kartet"]
    ZoomKart --> SkrivAdresse2["Bruker skriver inn 
    adresse"]
    SkrivAdresse2 --> TrykkSøk2["Bruker 
    trykker 
    søkeknapp"]
    TrykkSøk2 --> InfoSheet

    %% Alternativflyt 7.x – bruker avbryter
    ValgLagreAvbryt -->|Avbryt| AvbrytHandling["Bruker
     trykker
     avbryt"]
    AvbrytHandling --> TilbakeMap

    %% Alternativflyt 5.x – ugyldig adresse
    ValgAdresseGyldig -->|Nei| FeilAdresse["Feilmelding vises"]
    FeilAdresse --> MapScreen
````

