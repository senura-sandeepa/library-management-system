## 3.4 Interface Segregation Principle (ISP) - Member 4

**Principle.** Clients should not be forced to depend on methods they do not use.

### Problem in the baseline
`ILibraryOperations` combined borrowing, returning, renewing, reserving, barcode printing, audio streaming and metadata export. A physical book had to provide `streamAudioFile()`, and non-lendable or digital items had to provide methods that made no sense for them, using empty bodies or exceptions.

### Refactoring
The fat interface was split into role-based contracts.

| Class | Interfaces |
|---|---|
| `PhysicalBook` | `IBorrowable`, `IReservable`, `IBarcodePrintable`, `IMetadataExportable` |
| `ReferenceBook` | `IBarcodePrintable`, `IMetadataExportable` |
| `DigitalMedia` | `IDigitalAccess`, `IMetadataExportable` |
| `BookCatalog` | `ISearchable` |

```mermaid
classDiagram
    class IBorrowable { <<interface>> +borrowItem(memberId) +returnItem() +renewLoan() }
    class IReservable { <<interface>> +reserve(memberId) +cancelReservation() }
    class ISearchable { <<interface>> +searchByTitle(title) +searchByAuthor(author) +searchByCategory(category) }
    class IDigitalAccess { <<interface>> +download() +stream() }
    class IBarcodePrintable { <<interface>> +printBarcodeLabel() }
    class IMetadataExportable { <<interface>> +exportMetadata() String }
    class LibraryItem { <<abstract>> }
    IMetadataExportable <|.. LibraryItem
    LibraryItem <|-- PhysicalBook
    LibraryItem <|-- ReferenceBook
    LibraryItem <|-- DigitalMedia
    IBorrowable <|.. PhysicalBook
    IReservable <|.. PhysicalBook
    IBarcodePrintable <|.. PhysicalBook
    IBarcodePrintable <|.. ReferenceBook
    IDigitalAccess <|.. DigitalMedia
    ISearchable <|.. BookCatalog
    BookCatalog o-- LibraryItem
```

### Benefits
- No implementing class contains a dummy method or throws an unsupported-operation exception.
- A change to one contract affects only the classes that use it.
- Client code states exactly what it needs, for example `lend(IBorrowable item, ...)`.
- Passing a `ReferenceBook` to `lend` is rejected at compile time instead of failing at runtime.
