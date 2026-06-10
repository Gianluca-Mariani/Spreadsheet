package spreadsheet;

import spreadsheet.controller.ControllerImpl;
import spreadsheet.model.Coord;
import spreadsheet.model.WorksheetBuilderImpl;
import spreadsheet.model.Worksheet;
import spreadsheet.model.WorksheetImpl;
import spreadsheet.model.WorksheetReader;
import spreadsheet.sexp.Parser;
import spreadsheet.sexp.Sexp;
import spreadsheet.view.GuiView;
import spreadsheet.view.TextualView;
import spreadsheet.view.View;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.Reader;
import java.util.List;

/**
 * The main class for our program.
 */
public final class SpreadsheetApp {

  private final static int DEFAULT_ROWS = 100;
  private final static int DEFAULT_COLS = 100;

  private SpreadsheetApp() {
    // Utility class
  }

  /**
   * The main entry point.
   */
  public static void main(String[] args) {
    if (args == null || args.length == 0) {
      printUsage();
      return;
    }

    Worksheet worksheet;
    if (args[0].equals("-in")) {
      if (args.length < 2) {
        printUsage();
        return;
      }
      // Read spreadsheet from input file
      worksheet = readModel(args[1]);
      if (worksheet == null) {
        return;
      }
    } else if (args[0].equals("-gui")) {
      if (args.length != 1) {
        printUsage();
        return;
      }
      // Start gui with empty spreadsheet
      worksheet = new WorksheetImpl(DEFAULT_ROWS, DEFAULT_COLS);
      startGui(worksheet);
      return;
    } else {
      printUsage();
      return;
    }

    if (args.length < 3) {
      printUsage();
      return;
    }
    if (args[2].equals("-gui")) {
      if (args.length != 3) {
        printUsage();
        return;
      }
      // Start gui with spreadsheet from input file
      startGui(worksheet);
    } else {
      if (args.length != 4) {
        printUsage();
        return;
      }
      if (args[2].equals("-eval")) {
        evalCell(worksheet, args[3]);
      } else if (args[2].equals("-save")) {
        saveSheet(worksheet, args[3]);
      } else {
        printUsage();
      }
    }
  }

  /**
   * Reads a worksheet from a file.
   */
  private static Worksheet readModel(String filename) {
    try (Reader r = new FileReader(filename)) {
      return WorksheetReader.read(new WorksheetBuilderImpl(DEFAULT_ROWS, DEFAULT_COLS), r);
    } catch (IOException e) {
      System.err.println("Error reading file: " + e.getMessage());
      return null;
    }
  }

  /**
   * Launches the GUI for the given worksheet.
   */
  private static void startGui(Worksheet worksheet) {
    View v = new GuiView(worksheet, DEFAULT_ROWS, DEFAULT_COLS);
    new ControllerImpl(worksheet, v, DEFAULT_ROWS, DEFAULT_COLS);
  }

  /**
   * Prints the evaluated value of a cell.
   */
  private static void evalCell(Worksheet worksheet, String cell) {
    try {
      List<Coord> coordList = Parser.parseCoords(cell);
      if (coordList == null || coordList.size() != 1) {
        System.err.println("Invalid coordinate: " + cell);
      } else {
        try {
          Sexp result = worksheet.getEvaluatedCell(coordList.get(0));
          System.out.println(result);
        } catch (IllegalStateException e) {
          System.err.println(e.getMessage());
        }
      }

    } catch (IllegalArgumentException e) {
      System.err.println("Error parsing coordinates: " + e.getMessage());
    }
  }

  /**
   * Saves the worksheet to a file.
   */
  private static void saveSheet(Worksheet worksheet, String filename) {
    File file = new File(filename);
    try (PrintWriter writer = new PrintWriter(file)) {
      TextualView textView = new TextualView(writer, worksheet);
      textView.writeFile();
    } catch (IOException e) {
      System.err.println("Invalid output file: " + e.getMessage());
    }
  }

  /**
   * Prints the expected command-line arguments for running the application.
   */
  private static void printUsage() {
    System.err.println(
        "Usage:\n"
            + "  -gui\n"
            + "  -in <file> -gui\n"
            + "  -in <file> -eval <cell>\n"
            + "  -in <file> -save <file>");
  }
}
