package spreadsheet.view;

import spreadsheet.controller.Controller;
import spreadsheet.model.Coord;
import spreadsheet.model.Worksheet;
import spreadsheet.sexp.Sexp;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.border.LineBorder;

/**
 * View class that renders the model with a GUI.
 */
public class GuiView extends JFrame implements View {

  private final List<List<String>> cellsCopy = new ArrayList<>();
  private final List<List<String>> cellsFormulaCopy = new ArrayList<>();
  private final List<List<JPanel>> cellPanels = new ArrayList<>();
  private final List<List<JLabel>> cellLabels = new ArrayList<>();
  private JTextField formulaBar;
  private JPanel gridPanel;
  private Controller controller;
  private final int noRows;
  private final int noCols;
  private int selectedRow;
  private int selectedCol;

  private static final int CELL_WIDTH = 100;
  private static final int CELL_HEIGHT = 40;
  private static final int DEFAULT_WINDOW_X = 200;
  private static final int DEFAULT_WINDOW_Y = 200;
  private static final int FORMULA_BAR_COLUMNS = 40;
  private static final int FORMULA_FONT_SIZE = 20;
  private static final int DEFAULT_WINDOW_WIDTH = 500;
  private static final int DEFAULT_WINDOW_HEIGHT = 300;
  private static final int SCROLL_INCREMENT = 20;
  private static final int SELECTED_BORDER_WIDTH = 2;

  public GuiView(Worksheet worksheet, int noRows, int noCols) {
    // Create frame (full-screen)
    super("Spreadsheet"); // Calls super constructor and sets window title
    setSize(DEFAULT_WINDOW_WIDTH,
        DEFAULT_WINDOW_HEIGHT); // Set default size of non-maximized window
    setLocation(DEFAULT_WINDOW_X, DEFAULT_WINDOW_Y); // Set location of non-maximized window
    setExtendedState(JFrame.MAXIMIZED_BOTH); // Maximize the window
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // Program exits when closing window

    // Copy model locally (both formulas and evaluated values)
    this.noRows = noRows;
    this.noCols = noCols;
    this.initializeDisplayedValues(worksheet);
    this.initializeFormulas(worksheet);

    // Set A1 as default selected cell
    this.selectedRow = 0;
    this.selectedCol = 0;

    // Add UI parts
    add(createToolbar(), BorderLayout.NORTH);
    add(createScrollPane(), BorderLayout.CENTER);

    // Display GUI and focus on cell-grid
    this.setVisible(true);
    SwingUtilities.invokeLater(() -> gridPanel.requestFocusInWindow());
  }

  @Override
  public void setCell(int col, int row, String contents) {
    int row0 = row - 1;
    int col0 = col - 1;
    if (row0 < 0 || row0 >= noRows || col0 < 0 || col0 >= noCols) {
      throw new IllegalArgumentException("Invalid cell coordinates: " + new Coord(col, row));
    }
    this.cellsCopy.get(row0).set(col0, contents);
  }

  @Override
  public void linkController(Controller controller) {
    this.controller = controller;
  }

  /**
   * Initializes all cells with cell evaluation as string.
   */
  private void initializeDisplayedValues(Worksheet worksheet) {
    for (int i = 0; i < noRows; i++) {
      List<String> row = new ArrayList<>(noCols);
      for (int j = 0; j < noCols; j++) {
        Sexp current = worksheet.getEvaluatedCell(new Coord(j + 1, i + 1));
        if (current != null) {
          row.add(current.toString());
        } else {
          row.add("");
        }
      }
      this.cellsCopy.add(row);
    }
  }

  /**
   * Initializes all formula cells with cell formula.
   */
  private void initializeFormulas(Worksheet worksheet) {
    for (int i = 0; i < noRows; i++) {
      List<String> row = new ArrayList<>(noCols);
      for (int j = 0; j < noCols; j++) {
        String current = worksheet.getStringCell(new Coord(j + 1, i + 1));
        int firstSpace = current.indexOf(' ');
        String result =
            (firstSpace != -1) ? current.substring(firstSpace + 1) : ""; // Remove cell name
        row.add(result);
      }
      this.cellsFormulaCopy.add(row);
    }
  }

  /**
   * Creates the toolbar containing the formula bar and action buttons.
   *
   * @return the toolbar panel
   */
  private JPanel createToolbar() {
    // Add formula bar
    JPanel toolbar = new JPanel(new BorderLayout());
    JTextField formulaBar = new JTextField(FORMULA_BAR_COLUMNS);
    formulaBar.setFont(new Font("SansSerif", Font.PLAIN, FORMULA_FONT_SIZE));
    formulaBar.addActionListener(e -> evaluateCell());
    this.formulaBar = formulaBar;

    // Add save button
    JPanel buttonPanel = createButtonPanel();

    // Add buttons (west) + formula bar (center)
    toolbar.add(buttonPanel, BorderLayout.WEST);
    toolbar.add(formulaBar, BorderLayout.CENTER);
    return toolbar;
  }

  /**
   * Create the three buttons for save, Ok and clear
   *
   * @return the three buttons
   */
  private JPanel createButtonPanel() {
    JButton saveButton = new JButton("✎");
    saveButton.addActionListener(e -> this.saveWorksheet());

    // Add Tick and Cross buttons
    JButton recalcButton = new JButton("✔");
    recalcButton.addActionListener(e -> this.evaluateCell());
    JButton clearButton = new JButton("✘");
    clearButton.addActionListener(e -> this.clearText());

    // Left side: buttons in a row
    JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    buttonPanel.add(saveButton);
    buttonPanel.add(recalcButton);
    buttonPanel.add(clearButton);
    return buttonPanel;
  }

  /**
   * Create scroll pane with cell-grid in it
   *
   * @return initialized scroll pane
   */
  private JScrollPane createScrollPane() {
    // Add keyboard controls
    JPanel gridPanel = createGridPanel();

    // Add header cell to each column
    JPanel cell = new JPanel();
    cell.setBorder(new LineBorder(Color.BLACK));
    cell.setPreferredSize(new Dimension(CELL_WIDTH, CELL_HEIGHT));
    cell.setBackground(Color.GRAY);
    gridPanel.add(cell);
    for (int j = 0; j < noCols; j++) {
      cell = new JPanel();
      cell.setBorder(new LineBorder(Color.BLACK));
      cell.setPreferredSize(new Dimension(CELL_WIDTH, CELL_HEIGHT));
      cell.add(new JLabel(Coord.colIndexToName(j + 1)));
      cell.setBackground(Color.GRAY);
      gridPanel.add(cell);
    }

    for (int i = 0; i < noRows; i++) {
      // Add header cell to each row
      cell = new JPanel();
      cell.setBorder(new LineBorder(Color.BLACK));
      cell.setPreferredSize(new Dimension(CELL_WIDTH, CELL_HEIGHT));
      cell.add(new JLabel(String.valueOf(i + 1)));
      cell.setBackground(Color.GRAY);
      gridPanel.add(cell);

      List<JPanel> row = new ArrayList<>();
      List<JLabel> labelRow = new ArrayList<>();
      for (int j = 0; j < noCols; j++) {
        String value = this.cellsCopy.get(i).get(j);

        // Each cell is a panel
        cell = new JPanel();
        cell.setBorder(new LineBorder(Color.BLACK)); // Add border
        cell.setPreferredSize(new Dimension(CELL_WIDTH, CELL_HEIGHT)); // Fixed size cell
        JLabel label = new JLabel(String.valueOf(value));
        cell.add(label); // Show value as panel label
        gridPanel.add(cell); // Add cell to grid
        row.add(cell);
        labelRow.add(label);

        // Add selection behavior
        final int fixedRow = i;
        final int fixedCol = j;
        cell.addMouseListener(new MouseAdapter() {
          @Override
          public void mouseClicked(MouseEvent e) {
            selectCell(fixedRow, fixedCol);
            gridPanel.requestFocusInWindow();
          }
        });

      }
      this.cellPanels.add(row); // Store references to each cell
      this.cellLabels.add(labelRow); // Store references to each cell label
    }
    this.selectCell(this.selectedRow, this.selectedCol);

    // Wrap grid in scroll pane
    JScrollPane scrollPane = new JScrollPane(gridPanel);

    // Always show the two bars
    scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
    scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

    // Set scroll-bar sensitivity
    scrollPane.getHorizontalScrollBar().setUnitIncrement(SCROLL_INCREMENT);
    scrollPane.getVerticalScrollBar().setUnitIncrement(SCROLL_INCREMENT);
    return scrollPane;
  }

  /**
   * Creates the spreadsheet grid and configures keyboard navigation.
   *
   * @return the grid panel
   */
  private JPanel createGridPanel() {
    JPanel gridPanel = new JPanel(new GridLayout(noRows + 1, noCols + 1));
    gridPanel.setFocusable(true);
    this.gridPanel = gridPanel;

    InputMap im = gridPanel.getInputMap(JComponent.WHEN_FOCUSED);
    ActionMap am = gridPanel.getActionMap();

    // Up
    im.put(KeyStroke.getKeyStroke("UP"), "moveUp");
    am.put("moveUp", new AbstractAction() {
      @Override
      public void actionPerformed(ActionEvent e) {
        if (selectedRow > 0) {
          selectCell(selectedRow - 1, selectedCol);
        }
      }
    });

    // Down
    im.put(KeyStroke.getKeyStroke("DOWN"), "moveDown");
    am.put("moveDown", new AbstractAction() {
      @Override
      public void actionPerformed(ActionEvent e) {
        if (selectedRow < noRows - 1) {
          selectCell(selectedRow + 1, selectedCol);
        }
      }
    });

    // Left
    im.put(KeyStroke.getKeyStroke("LEFT"), "moveLeft");
    am.put("moveLeft", new AbstractAction() {
      @Override
      public void actionPerformed(ActionEvent e) {
        if (selectedCol > 0) {
          selectCell(selectedRow, selectedCol - 1);
        }
      }
    });

    // Right
    im.put(KeyStroke.getKeyStroke("RIGHT"), "moveRight");
    am.put("moveRight", new AbstractAction() {
      @Override
      public void actionPerformed(ActionEvent e) {
        if (selectedCol < noCols - 1) {
          selectCell(selectedRow, selectedCol + 1);
        }
      }
    });
    return gridPanel;
  }

  /**
   * Highlights the selected cell in the GUI and renders its formula in the formula bar
   *
   * @param row selected row cell
   * @param col selected column cell
   */
  private void selectCell(int row, int col) {
    if (row < 0 || row >= noRows || col < 0 || col >= noCols) {
      return;
    }
    // Clear old selection
    this.cellPanels.get(this.selectedRow).get(this.selectedCol)
        .setBorder(new LineBorder(Color.BLACK));

    // Highlight new selection
    this.cellPanels.get(row).get(col).setBorder(new LineBorder(Color.BLUE, SELECTED_BORDER_WIDTH));
    this.formulaBar.setText(this.cellsFormulaCopy.get(row).get(col));

    // Store update
    this.selectedRow = row;
    this.selectedCol = col;
  }

  /**
   * Evaluates the formula in the selected cell, and updates all cells dependent on it
   */
  private void evaluateCell() {
    String formula = this.formulaBar.getText();
    try {
      this.controller.updateModel(this.selectedCol, this.selectedRow,
          formula); // Call controller to update model
      this.cellsFormulaCopy.get(this.selectedRow)
          .set(this.selectedCol, formula); // Update formula list
      if (selectedRow < noRows - 1) { // Move selector to cell beneath
        selectCell(selectedRow + 1, selectedCol);
      }
      this.gridPanel.requestFocusInWindow(); // Focus back on grid
      this.refreshLabels();
    } catch (IllegalStateException e) {
      JOptionPane.showMessageDialog(this,
          // parent component (use `null` if none)
          e.getMessage(), // message
          "Error",                    // title of the popup
          JOptionPane.ERROR_MESSAGE   // icon type
      );
    }
  }

  /**
   * Clears the text of the formula bar (does not alter its underlying value)
   */
  private void clearText() {
    this.formulaBar.setText("");
  }

  /**
   * Refreshes all displayed cell values.
   */
  private void refreshLabels() {
    for (int i = 0; i < noRows; i++) {
      for (int j = 0; j < noCols; j++) {
        this.cellLabels.get(i).get(j).setText(this.cellsCopy.get(i).get(j));
      }
    }
  }

  /**
   * Saves the current worksheet to a file selected by the user.
   */
  private void saveWorksheet() {
    JFileChooser chooser = new JFileChooser(new File("./examplesheets"));
    chooser.setDialogTitle("Save Spreadsheet");

    if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
      String path = chooser.getSelectedFile().getAbsolutePath();
      this.controller.saveModel(path);
    }
  }
}
