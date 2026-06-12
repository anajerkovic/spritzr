# Spritzr

Spritzr je Android mobilna aplikacija za otkrivanje, pregled i spremanje recepata za koktele, razvijena u Kotlinu uz Jetpack Compose.

## Značajke

- **Prijava i registracija** korisnika putem Firebase Authentication
- **Pregled koktela** – popularni kokteli, kategorije i tražilica na početnom zaslonu
- **Detalji recepta** – sastojci i upute za pripremu za svaki koktel
- **Moji favoriti** – spremanje koktela u zbirku favorita uz mogućnost dodavanja osobne bilješke (pohranjeno u Firestore)
- **Shake to Discover** – protresanjem uređaja (senzor akcelerometra) aplikacija predlaže nasumični koktel i prikazuje sustavsku obavijest

## Tehnologije

- **Kotlin** + **Jetpack Compose** (Material 3, Navigation Compose)
- **Retrofit** – dohvaćanje podataka s [TheCocktailDB API](https://www.thecocktaildb.com/api.php)
- **Firebase Authentication** – prijava i registracija korisnika
- **Firebase Firestore** – pohrana favorita i bilješki
- **Coil** – asinkrono učitavanje slika
- **Android Sensors API** – detekcija protresanja uređaja

## Pokretanje projekta

1. Kloniraj repozitorij
2. Otvori projekt u Android Studiju
3. Dodaj svoju `google-services.json` datoteku u `app/` direktorij (Firebase konfiguracija)
4. Pokreni aplikaciju na emulatoru ili fizičkom uređaju
