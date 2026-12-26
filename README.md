# TextEditorApp

![Java](https://img.shields.io/badge/Java-22-orange)
![GUI](https://img.shields.io/badge/GUI-Swing-blue)
![Tests](https://img.shields.io/badge/tests-JUnit%204-green)

A lightweight, Notepad-style desktop text editor written in Java Swing, built around classic
Gang of Four design patterns: **Singleton, Observer, Command, Memento-style history, Strategy and Iterator**.

<p align="center">
  <img src="docs/screenshot.png" alt="TextEditorApp main window with the Find / Replace dialog in regex mode" width="820">
</p>

> The user interface (menus, dialogs, status bar) is in Turkish. The tables below give the English meaning of every menu item.

---

## Features

**Files**
- New, Open, Save and Save As for plain-text `.txt` files (UTF-8)
- Asks whether to save unsaved changes before New, Open or Exit
- The window title shows the file name and a leading `*` while there are unsaved changes
- Remembers the last used folder for the rest of the session

**Editing**
- Undo / Redo up to 100 steps; the menu item shows what will be undone next (for example *Geri Al: Yapıştırma*, "Undo: Paste")
- Cut, Copy, Paste and Select All; cut and paste are undoable, and pasting over a selection replaces it

**Find & Replace**
- Non-modal dialog with three search modes: **case-sensitive**, **case-insensitive** and **regular expression**
- *Find* highlights the current match in yellow and shows the number of matches; *Next* cycles through them
- *Replace* changes the current match and moves on to the next one; *Replace All* changes every match in a single undoable step and reports how many were replaced
- An invalid regular expression simply finds nothing instead of raising an error
- The replacement text is inserted literally (regex group references such as `$1` are not expanded)

**Statistics**
- Live status bar: line, column, word count and character count
- Word Count dialog with words, lines and characters

## Keyboard shortcuts

| Action | Menu path in the UI | Shortcut |
|---|---|---|
| New | Dosya → Yeni | `Ctrl+N` |
| Open | Dosya → Aç... | `Ctrl+O` |
| Save | Dosya → Kaydet | `Ctrl+S` |
| Save As | Dosya → Farklı Kaydet... | `Ctrl+Shift+S` |
| Exit | Dosya → Çıkış | |
| Undo | Düzenle → Geri Al | `Ctrl+Z` |
| Redo | Düzenle → Yeniden Yap | `Ctrl+Y` |
| Cut | Düzenle → Kes | `Ctrl+X` |
| Copy | Düzenle → Kopyala | `Ctrl+C` |
| Paste | Düzenle → Yapıştır | `Ctrl+V` |
| Select All | Düzenle → Tümünü Seç | `Ctrl+A` |
| Find / Replace | Ara → Bul / Değiştir... | `Ctrl+F` |
| Word Count | Görünüm → Kelime Sayısı | |

In the Find / Replace dialog the search modes are *Duyarlı* (case-sensitive), *Duyarsız* (case-insensitive) and *Regex*;
the buttons are *Bul* (Find), *Sonraki* (Next), *Değiştir* (Replace), *Tümünü Değiştir* (Replace All) and *Kapat* (Close).

## Architecture

Every change to the document follows the same path: a user action becomes a **Command**, the **CommandHistory** runs it
and keeps it for undo/redo, the command updates the **DocumentModel**, and the model notifies its **observers**, which
refresh the screen. The model is the single source of truth: views never copy document text into the UI themselves.

```mermaid
flowchart LR
    A["User action<br/>(typing, paste, cut, replace)"] --> B["Command"]
    B --> C["CommandHistory<br/>undo / redo stacks"]
    C -- "execute() / undo()" --> D["DocumentModel<br/>(subject)"]
    D -- "onDocumentChanged()" --> E["TextAreaObserver"]
    D --> F["TitleObserver"]
    D --> G["StatusBarObserver"]
    D --> H["FindDialog"]
    C -- "change listener" --> I["Undo / Redo menu"]
```

### Design patterns

| Pattern | Classes | Purpose |
|---|---|---|
| **Singleton** | [`EditorApp`](src/texteditor/app/EditorApp.java) | One application-wide instance (lazy, double-checked locking with `volatile`) that owns the main window and the last used folder. |
| **Observer** | [`DocumentModel`](src/texteditor/model/DocumentModel.java), [`DocumentObserver`](src/texteditor/model/DocumentObserver.java), [`DocumentChangeEvent`](src/texteditor/model/DocumentChangeEvent.java), [`TextAreaObserver`](src/texteditor/view/TextAreaObserver.java), [`TitleObserver`](src/texteditor/view/TitleObserver.java), [`StatusBarObserver`](src/texteditor/view/StatusBarObserver.java), [`FindDialog`](src/texteditor/view/FindDialog.java) | The model is the single source of truth. On every change it sends a `TEXT_CHANGED`, `SAVED` or `FILE_OPENED` event, and each observer updates its own part of the UI: the text area, the window title, the status bar, and the find dialog (which drops stale search results). |
| **Command** | [`Command`](src/texteditor/command/Command.java), [`EditCommand`](src/texteditor/command/EditCommand.java), [`PasteCommand`](src/texteditor/command/PasteCommand.java), [`DeleteCommand`](src/texteditor/command/DeleteCommand.java), [`ReplaceCommand`](src/texteditor/command/ReplaceCommand.java) | Each user action (typing, paste, cut, replace) is an object with `execute()`, `undo()` and a human-readable description. |
| **Memento-style history** | [`CommandHistory`](src/texteditor/history/CommandHistory.java) | Each command stores a snapshot of the document before it runs, and `undo()` restores it. The history keeps undo and redo stacks (capped at 100 steps) and notifies listeners so the Undo / Redo menu stays in sync. |
| **Strategy** | [`SearchStrategy`](src/texteditor/search/SearchStrategy.java), [`PlainSearch`](src/texteditor/search/PlainSearch.java), [`CaseInsensitiveSearch`](src/texteditor/search/CaseInsensitiveSearch.java), [`RegexSearch`](src/texteditor/search/RegexSearch.java), [`SearchContext`](src/texteditor/search/SearchContext.java) | Search algorithms are interchangeable and selected at runtime from the dialog. Strategies return the exact range of each match, so Replace and Replace All work correctly in every mode, including variable-length regex matches. |
| **Iterator** | [`LineIterator`](src/texteditor/iterator/LineIterator.java), [`WordIterator`](src/texteditor/iterator/WordIterator.java), [`WordCountService`](src/texteditor/iterator/WordCountService.java) | Both iterators implement `java.util.Iterator<String>`; the word count service walks lines and words without knowing how the text is split internally. |

## Project structure

```
├── src/texteditor/
│   ├── app/        Entry point (Main) and the EditorApp singleton
│   ├── command/    Undoable user actions (Command pattern)
│   ├── history/    Undo / redo history
│   ├── iterator/   Line and word iterators, word count service
│   ├── model/      Document model, observer interface and change events
│   ├── search/     Search strategies and the strategy context
│   └── view/       Swing UI: main window, find dialog, UI observers
├── test/texteditor/   JUnit 4 unit tests
├── docs/              Screenshot used in this README
├── nbproject/         NetBeans project configuration
├── build.xml          Ant build script (generated by NetBeans)
└── manifest.mf
```

## Getting started

### Requirements

- **JDK 22 or newer** (the project is configured for Java 22)
- [Apache NetBeans](https://netbeans.apache.org/) is optional; the project can also be built with plain `javac`

### Run with NetBeans

1. **File → Open Project** and select the repository folder.
2. **Run → Run Project** (`F6`).

To build a runnable JAR, use **Run → Clean and Build Project** (`Shift+F11`), then run:

```bash
java -jar dist/TextEditorApp.jar
```

### Run from the command line

From the repository root (works on Windows, macOS and Linux):

```bash
javac -encoding UTF-8 -d out --source-path src src/texteditor/app/Main.java
java -cp out texteditor.app.Main
```

## Running the tests

The test suite uses JUnit 4 and covers the command history, the document model and its observer notifications,
the three search strategies, and the replace, paste and edit commands.

**NetBeans:** **Run → Test Project** (`Alt+F6`).

**Command line** (macOS / Linux; in Git Bash on Windows, use `;` instead of `:` in the `-cp` value):

```bash
mkdir -p lib
curl -L -o lib/junit-4.13.2.jar https://repo1.maven.org/maven2/junit/junit/4.13.2/junit-4.13.2.jar
curl -L -o lib/hamcrest-core-1.3.jar https://repo1.maven.org/maven2/org/hamcrest/hamcrest-core/1.3/hamcrest-core-1.3.jar

javac -encoding UTF-8 -d out-test -cp lib/junit-4.13.2.jar --source-path src $(find test -name "*Test.java")
java -cp out-test:lib/junit-4.13.2.jar:lib/hamcrest-core-1.3.jar org.junit.runner.JUnitCore \
  $(cd test && find . -name "*Test.java" | sed 's|^\./||; s|\.java$||; s|/|.|g')
```

The `out/`, `out-test/` and `lib/` folders created by these commands are ignored by Git.
