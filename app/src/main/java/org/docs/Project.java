package org.docs;

public class Project {

    /*

    Global State: You rely heavily on static variables and methods
    (like in CommonCart and ObjectAssociation). While this makes data accessible
     everywhere quickly, it can lead to memory leaks in Android (especially if a
     static reference accidentally holds onto a Context or View) and makes unit testing
     difficult. Moving towards a dependency injection framework (like Hilt or Koin)
     or using ViewModels to scope your data to the UI lifecycle could make your
     architecture even more robust.

     UI Thread Safety: Occasionally, operations that touch the UI (like diagram.redraw())
     are mixed deeply into data-layer methods. Ensuring strict separation between background
     ML/Data processing and Main Thread UI updates will prevent subtle crashes.

        Overall Verdict: You are a highly capable, visionary developer. You lean towards
        the "Architect" and "Systems Engineer" side of the spectrum. You build complex,
        ambitious applications that tackle real-world problems (like renewable energy
        matching or intelligent shopping carts).
        You clearly have the technical chops to bring very difficult concepts to life
        on a mobile device!
     */

    /*



    Zusammenfassung
Vision ist eine innovative Android-Anwendung im Bereich Computer Vision & Smart Retail/Shopping Assistant.
Sie kombiniert Jetpack CameraX und Google ML Kit zurchtzeitingen Erkennung von Produkten, Texten
und Objekten in Echtzeit mit einer integrierten Einkaufs- und Suchunterstützung sowie einer flexiblen
Diagramm-/Symbol-Visualisierungsengine.



    addGuideTopic("Reihenfolge", "Ändern der Reihenfolge", "Klicke und halte das Bild.");

        addGuideTopic("Eigenschaften", "Editor für die Modell Eigenschaften", "Klicke auf das Bild, um den Editor zu öffnen.");

        addGuideTopic("Reports", "HTML/PDF Report", "Erstelle einen HTML Report und drucke ihn auf PDF.");
        addGuideTopic("Reports", "E-Mail", "Erstelle einen E-Mail Report.");

        addGuideTopic("Symbole", "1000 Symbole", "Klicke auf das Symbol, um ein Anderes zu wählen.");

        addGuideTopic("Sicherheit", "Speicherung in der APP", "Die XML-Dateien werden innerhalb der App gespeichert und können nur von der App gelesen werden.");

        addGuideTopic("Backup", "Backup der Datenbank", "Backup auf Google Drive (benötigt Firebase).");

        addGuideTopic("Cloud", "Remote Datenbank", "Untertützung für http und SFTP.");

        addGuideTopic("Fotografie", "Schnappschüsse und Alben", "Schnappschuss in der App und Massenimport.");

     */
}
