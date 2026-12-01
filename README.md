# UniversalDatabase 📱🗄️📊

**UniversalDatabase** is a feature-rich Android application designed for diagram management, architectural modeling, database/storage organization, and remote network/SSH operations. Built with modern Android UI components and robust data persistence utilities, UniversalDatabase empowers users to manage complex schemas, networks, software models, and archives directly from their Android device.

## History
 - Developed 2009 in an eclipse project for exposé creation.
 - Adopted to Android 2014.
 + Scenarios: Image Descriptions, Locations/Tracks, Workflow Design, KI recognition and more.

---
<!-- [View on GitHub](https://github.com/MuzSumer/UniversalDatabase) -->
[![GitHub Repository](https://img.shields.io/badge/GitHub-UniversalDatabase-blue?logo=github)](https://github.com/MuzSumer/UniversalDatabase)
---
## 🚀 Key Features

- **📊 Advanced Diagram & Model Management**: 
  - Create, edit, and visualize hierarchical diagrams, cells, folders, and custom symbols.
  - Interactive diagram navigators, software architecture views, and pool management.
- **🔌 Robust Data & Storage Connectors**:
  - XML configuration and file system connectors for seamless import, export, and synchronization of diagram and metadata models.
- **🌐 Secure Remote Networking (SSH / SFTP)**:
  - Integrated **JSch** (`com.jcraft.jsch`) library enabling secure shell, SFTP file transfer, port forwarding, and remote server connectivity.
- **🗂️ Fragment-Driven Modular Navigation**:
  - Multi-tab/fragment architecture including `NavigatorFragment`, `SoftwareFragment`, `NetworkFragment`, `PoolFragment`, and `ArchiveFragment`.
- **🛠️ Powerful Editors & Dialogs**:
  - Specialized dialogs and activities for editing cell properties, folder structures, symbols, and metadata configurations.
- **💾 Backup, Restore & Settings**:
  - Built-in data backup utilities, configuration settings, and interactive user guides.

---
## coding sample
---

```
final static String folder = "TEMP";
final static String namespace = "temp.xml";
final static String version = "*";

UniversalDiagram diagram = new DiagramExpose(getApplicationContext(), version);
UniversalStore store = new DiagramStore(new AndroidXMLConnector(aboutVersion), diagram, namespace);
diagram.createStore(store, namespace, folder);

UniversalModel model = diagram.appendModel("title", "subject");
model.setContent("content");

```

---
## visual sample
---

<table>
  <tr>
    <td width="300">
      <img src="app/src/main/assets/screenshots/diagram.png" alt="Diagram" width="300" />
    </td>
    <td width="300">

      UniversalDiagram diagram;

      final static String folder = "TEMP";
      final static String namespace = "temp.xml";
      final static String version = "*";

      protected void onCreate(Bundle savedInstanceState)...
      super.onCreate(savedInstanceState);

      View view = LayoutInflater.inflate(R.layout.um_diagram);
      diagram = createDiagram(view, folder, namespace, version,
      R.layout.um_view_with_date);

      UniversalModel model = diagram.appendModel("title", "subject");
      model.setContent("content");

</td>
  </tr>
</table>

---
## Hierarchical Diagram
---

<table>
  <tr>
    <td width="30%">

<img src="app/src/main/assets/screenshots/diagram_hierarchy.png" alt="Diagram" width="300" />

</td>

<td width="30%">

<img src="app/src/main/assets/screenshots/diagram_sections.png" alt="Diagram" width="300" />

</td>
</tr>
</table>



```


---


## 🏗️ Project Architecture & Package Structure

The codebase is organized under the `universal` and `com.jcraft.jsch` packages:

```text
universal/
├── database/                # Android Activities, Fragments, and App UI
│   ├── diagram/             # Navigator, Network, Software, Pool, & Archive Fragments
│   ├── AppAbout.java        # About & Info activity
│   ├── AppBackup.java       # Backup & Data management
│   ├── AppGuide.java        # In-app user guide & documentation
│   ├── AppSettings.java     # Application preferences & settings
│   └── Welcome.java         # Welcome / Splash screen
│
└── model/                   # Core Domain Models & Utilities
    ├── components/          # ViewModels, Browsers, and Layout controllers
    ├── data/                # XML, FileSystem, & Diagram Connectors
    ├── dialog/              # Editors for Cells, Folders, Symbols, & Properties
    ├── impl/                # Diagram storage, exposure, and model implementations
    ├── meta/                # Meta models (UniversalCell, UniversalDiagram, UniversalStore)
    └── view/                # Abstract cell and navigator views
com/
└── jcraft/jsch/             # Embedded Java Secure Channel (SSH/SFTP) library
```

---

## 🛠️ Tech Stack & Dependencies

- **Platform**: Android (Min SDK: 26, Compile/Target SDK: 36)
- **Language**: Java 11
- **UI Components**: Android Jetpack (`Fragment`, `RecyclerView`, `ConstraintLayout`, `GridLayout`, `Lifecycle`, `LiveData`, `ViewModel`, `Preference`)
- **Networking & Security**: JSch (Java Secure Channel) for SSH2 / SFTP connectivity
- **Build System**: Gradle with Kotlin DSL (`build.gradle.kts`)

---

## 🚀 Getting Started

### Prerequisites
- [Android Studio](https://developer.android.com/studio) (Ladybug or newer recommended)
- JDK 11 or higher
- Android SDK Platform 36

### Building and Running
1. Clone the repository or open the project folder in Android Studio.
2. Synchronize project with Gradle files.
3. Connect an Android device or start an emulator (API level 26 or higher).
4. Run the `:app` module using Android Studio or via Gradle wrapper:
   ```bash
   ./gradlew assembleDebug
   ```

---

## 📄 License

This project is open source.
