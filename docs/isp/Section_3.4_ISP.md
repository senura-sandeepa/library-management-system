## 3.4 Interface Segregation Principle (ISP) - Member 4

**Principle.** Clients should not be forced to depend on methods they do not use.

### Problem in the baseline
The design-stage interface `ILibraryOperations` combined borrowing, returning, renewing, reserving, barcode printing, audio streaming and metadata export. A physical book had to provide `streamAudioFile()`, and non-lendable or digital items had to provide methods that made no sense for them, using empty bodies or exceptions.

### Refactoring
`LibraryOperations` was split into `BookManagement`, `MemberManagement`, `Circulation`, `FineCalculation`, `Notification` and `LoanReporting`. It now only extends them, so existing callers keep working. `Main` depends on the narrow interfaces.

Item behaviour was split the same way.

| Class | Interfaces |
|---|---|
| `PhysicalBook` (extends `Book`) | `CatalogItem`, `IBorrowable`, `IReservable`, `IBarcodePrintable` |
| `ReferenceBook` | `CatalogItem`, `IBarcodePrintable` |
| `DigitalMedia` | `CatalogItem`, `IDigitalAccess` |
| `BookCatalog` | `ISearchable` |

```mermaid
classDiagram
    BookManagement <|-- LibraryOperations
    MemberManagement <|-- LibraryOperations
    Circulation <|-- LibraryOperations
    FineCalculation <|-- LibraryOperations
    Notification <|-- LibraryOperations
    LoanReporting <|-- LibraryOperations
    LibraryOperations <|.. LibraryManager
    CatalogItem <|.. Book
    Book <|-- PhysicalBook
    CatalogItem <|.. ReferenceBook
    CatalogItem <|.. DigitalMedia
    IBorrowable <|.. PhysicalBook
    IReservable <|.. PhysicalBook
    IBarcodePrintable <|.. PhysicalBook
    IBarcodePrintable <|.. ReferenceBook
    IDigitalAccess <|.. DigitalMedia
    ISearchable <|.. BookCatalog
```

### Benefits
- No implementing class needs a dummy method or an unsupported-operation exception for these interfaces.
- A client depends only on the operations it uses.
- A `ReferenceBook` cannot be passed where an `IBorrowable` is required.
