# Spreadsheet Application

![CI](https://github.com/Gianluca-Mariani/Spreadsheet/actions/workflows/ci.yml/badge.svg)

A spreadsheet application written in Java that supports cell values, formulas, references, dependency tracking, and automatic updates through a graphical user interface.

This project was originally developed as part of the spreadsheet assignment sequence from Northeastern University's CS3500: Object-Oriented Design course and was further extended as a personal software engineering project.

## Features

* Store values in spreadsheet cells
* Create formulas with functions, cell references, and ranges
* Automatically propagate updates to dependent cells
* Detect and prevent cyclic references
* Graphical user interface (GUI) for interactive spreadsheet editing and file saving
* Command-line interface for evaluating spreadsheets, saving files, and launching the GUI in different modes
* Unit-tested core functionality

## Screenshots

The following screenshots demonstrate the main features of the application, including value entry, formula evaluation, dependency updates, and error handling.

### Main Window

![Main Window](docs/images/main-window.png)

### Cell Values

![Cell Values](docs/images/cell-values.png)

### Formula Evaluation

![Formula Evaluation](docs/images/formulas.png)

### Reference Updates

![Reference Updates](docs/images/references.png)

### Error Handling

![Error Handling](docs/images/errors.png)

## Architecture

The project follows a Model-View-Controller (MVC) design.

### Model

Responsible for:

* Spreadsheet data storage
* Formula parsing and evaluation
* Dependency tracking between cells
* Cycle detection to prevent invalid references

### View

Responsible for:

* Displaying the spreadsheet in a graphical grid interface
* Handling user interaction (cell editing, file actions)
* Presenting updated values from the model

### Controller

Responsible for:

* Applying user edits from the GUI to the model
* Triggering full view refresh after each update
* Saving the spreadsheet using a textual file representation

## Design Considerations

Each cell stores a list of referenced cells, forming a forward dependency structure where each cell knows what it depends on.

Reverse dependencies (i.e., which cells depend on a given cell) are not explicitly stored. Instead of maintaining a bidirectional dependency graph, the system recomputes evaluated values for all cells after each update.

This design prioritizes simplicity and correctness in an educational context.

## Technologies

* Java 17
* Maven
* JUnit 5
* Swing

## Requirements

* Java 17+
* Maven 3.8+

Verify installation:

```bash
java --version
mvn --version
```

## Building

Clone the repository:

```bash
git clone https://github.com/Gianluca-Mariani/Spreadsheet.git
cd Spreadsheet
```

Build the project and run all tests:

```bash
mvn clean package
```

This command compiles the project, runs the test suite, and creates an executable JAR file in the `target/` directory.

## Running

After building:

```bash
java -jar target/spreadsheet-1.0.0.jar [options]
```

The application can be launched in GUI mode or used through the command-line interface. See the Command Line Interface section below for the available options.

## Command Line Interface (CLI)

The application supports the following modes:

### Open GUI with a new empty spreadsheet

```bash
java -jar target/spreadsheet-1.0.0.jar -gui
```

### Open the GUI and load a spreadsheet file

```bash
java -jar target/spreadsheet-1.0.0.jar -in <file> -gui
```

### Evaluate a specific cell

```bash
java -jar target/spreadsheet-1.0.0.jar -in <file> -eval <cell>
```

### Save spreadsheet to a new file

```bash
java -jar target/spreadsheet-1.0.0.jar -in <file> -save <new-file>
```

## Cell Contents

Each cell may be:

- blank
- boolean value (`true` / `false`)
- numeric value (double)
- string (must be enclosed in double quotes `"..."`)
- formula (starts with `=`)

## Formulas

Formulas are written in prefix notation and always start with `=`.

### Syntax

`=(FUNCTION arg1 arg2 ...)`

### Formula elements

Formulas can include:

- literal values
- cell references (e.g., `A1`)
- rectangular ranges (e.g., `A1:B3`)
- function applications

## Supported Functions

### SUM
- Adds all numeric values from arguments
- Ignores non-numeric or empty values
- Returns `0` if no numeric values exist

### PRODUCT
- Multiplies all numeric values from arguments
- Ignores non-numeric or empty values
- Returns `0` if no numeric values exist

### <
- Compares exactly two numeric values
- Returns `true` if the first value is smaller than the second
- Errors if inputs are missing or invalid

### LONGER
- Compares exactly two strings
- Returns `true` if the first string is longer than the second
- Errors if inputs are missing or invalid

## GUI Usage

- Arrow keys: move between cells  
- Enter: apply changes
- ✎ button: save spreadsheet to file  
- ✓ button: apply changes
- X button: clear cell  

The GUI updates automatically after each change.

## File Format

Spreadsheet files are plain text files where each line defines a cell:

`<cell> <content>`

### Example

A1 10  
A2 true  
A3 "hello"  
A4 =(SUM A1 A2)  

### Rules

- Cells use coordinates like `A1`, `B2`, etc.
- Strings must be enclosed in double quotes (`"..."`)
- Formulas always start with `=`
- Formula syntax is defined in the **Formulas** section above

## Testing

Run the complete test suite:

```bash
mvn test
```

Current test coverage includes:

* Coordinate parsing
* Formula evaluation
* Cell references
* Cycle detection
* Invalid input handling
* Correctness of textual serialization via round-trip parsing tests

## Project Structure

```text
.
├── docs/
│   └── images/
├── src/
│   ├── main/
│   │   └── java/
│   │       └── spreadsheet/
│   │           ├── controller/
│   │           ├── model/
│   │           ├── sexp/
│   │           ├── view/
│   │           └── SpreadsheetApp.java
│   └── test/
│       ├── java/
│       └── resources/
├── pom.xml
├── README.md
└── LICENSE
```

## Example Files

The repository includes example spreadsheets that demonstrate supported features such as:

- basic values (numbers, booleans, strings)
- formulas and nested expressions
- cell references and ranges
- functions such as SUM, PRODUCT, and comparisons

Example files are located in:

`src/test/resources/examplesheets/`

These files can be loaded directly using the CLI options described above.

## Future Improvements

Possible future extensions include:

* CSV import/export
* Additional spreadsheet functions
* Undo/redo support
* Performance optimizations for large spreadsheets
* Enhanced GUI features

## Acknowledgements

The project was based on the "Beyond gOOD: A Simple Spreadsheet" assignment sequence from Northeastern University's CS3500: Object-Oriented Design course.

The course provided partial starter code and interface specifications. All remaining implementation was developed independently.

## License

This project is licensed under the MIT License.

See the LICENSE file for details.