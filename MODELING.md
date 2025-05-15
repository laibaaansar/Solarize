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
Use case diagram brukes for å se hvordan systemet og aktører forholdoer seg til hverandre. Det er en "beskrivelse" av hvordan systemet oppnår et mål av verdi for en aktør.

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


