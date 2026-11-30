package org;

public class UniversalDiagramConfig {

    /*
    private SymbolSetProvider symbolSetProvider;
    private DiagramStyle diagramStyle;
    private ModelPresentationFactory presentationFactory;
    private UniversalConnector connector;
    private DiagramEventListener eventListener;
    private FeedbackProvider feedbackProvider;
     */


    /*
    1. Data Storage & Persistence (UniversalConnector / UniversalStore)
        Different apps might store diagrams in Room DB, SQLite, raw XML/JSON, Cloud (Firebase/REST API), or Remote SSH/SFTP.
        •
        Data Connectors: Ability to plug in custom loaders/savers (e.g., RoomConnector, JsonConnector, CloudStore).
        •
        Exporter / Importers: Custom serializers to import/export formats like Mermaid.js, Graphviz/DOT, JSON, or SVG.

    2. User Interactions & Event Handlers (DiagramEventListener)
        Allow host apps to intercept or customize user actions without modifying the diagram core logic.
        •
        Cell Touch & Gesture Events: Callbacks for onCellClicked, onCellLongClicked, onCellDoubleTapped, or onCellDragged.
        •
        Custom Action Dispatcher: Overridable performAction(String action, UniversalModel model) for custom context menu options (e.g., "Export", "Share", "Duplicate").
        •
        Drag-and-Drop & Reordering Rules: Custom logic to determine whether a cell can be moved or nested inside another cell.

    3. Property Editors & Dialogs (EditorFactory)
        Host apps might need custom UI dialogs or bottom sheets for editing models.
        •
        Custom Property Dialogs: Factory to supply custom DialogFragments for editing cells, folders, or symbols.
        •
        Custom Schema & Metadata Types: Ability to provide custom arrays for cell types (R.array.type), ratings/states (R.array.rating), or custom key-value metadata fields.
        4. Layout & Canvas Engine (DiagramLayoutManager)
        Beyond visual styling, how nodes are positioned and arranged:
        •
        Layout Algorithms: Tree layout, Grid layout, Sectioned List layout, or Graph/Node-Link layout (NetworkLayout, CellNavigator).
        •
        Canvas Gestures: Overridable Zoom & Pan controls (ZoomableScrollView vs RecyclerView layout).

    5. Filtering, Search & Sorting Logic (ModelFilter)
        •
        Search / Query Logic: Custom search matching (e.g., fuzzy search, tag filtering, full-text search).
        •
        Sorting Rules: Sort by title, creation date, folder hierarchy, or priority.
        6. Sound & Haptic Feedback (FeedbackProvider)
        •
        Currently  Voice.java plays sound clicks via MediaActionSound.
        Making this an overridable interface allows host apps to swap in custom sound effects, Text-to-Speech (TTS), or disable sounds altogether.

     */
}
