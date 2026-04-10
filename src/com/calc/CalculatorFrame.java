package com.calc;

import javax.swing.*; //гд джф/б
import javax.swing.border.*; //грань
import java.awt.*; //интер , коло
import java.awt.event.*; //обр дейст
import java.util.List; //спис

public class CalculatorFrame extends JFrame {

    //Цвета темы
    private static final Color BG_DARK      = new Color(14,  16,  20);
    private static final Color BG_PANEL     = new Color(22,  26,  32);
    private static final Color BG_DISPLAY   = new Color(10,  12,  16);
    private static final Color BG_BTN       = new Color(34,  40,  50);
    private static final Color BG_BTN_OP    = new Color(30,  60,  100);
    private static final Color BG_BTN_EQ    = new Color(0,   120, 215);
    private static final Color BG_BTN_CLR   = new Color(80,  20,  20);
    private static final Color BG_BTN_SCI   = new Color(40,  35,  70);
    private static final Color BG_HISTORY   = new Color(18,  22,  28);
    private static final Color BG_HIST_ITEM = new Color(28,  34,  44);
    private static final Color ACCENT       = new Color(0,   120, 215);
    private static final Color TEXT_PRIMARY  = new Color(230, 232, 240);
    private static final Color TEXT_MUTED    = new Color(120, 130, 150);
    private static final Color TEXT_ACCENT   = new Color(100, 180, 255);
    private static final Color BORDER_COLOR  = new Color(45,  55,  72);

//Состояние
    private final CalculatorEngine engine  = new CalculatorEngine();
    private final HistoryManager   history = new HistoryManager();
    private final UnitConverter    conv    = new UnitConverter();

    private double  firstOperand   = 0;
    private String  currentOp      = "";
    private boolean newInput       = true;
    private boolean justCalculated = false;

    //UI компоненты
    private JLabel    displayLabel;
    private JLabel    expressionLabel;
    private JPanel    historyListPanel;
    private JTextArea convInput;
    private JComboBox<String> convFromBox;
    private JComboBox<String> convToBox;
    private JLabel    convResult;
    private JComboBox<String> convCategoryBox;
    private JTabbedPane tabs;

    //Шрифты
    private final Font fontDisplay  = new Font("Segoe UI", Font.BOLD, 38);
    private final Font fontExpr     = new Font("Segoe UI", Font.PLAIN, 14);
    private final Font fontBtn      = new Font("Segoe UI", Font.BOLD, 16);
    private final Font fontBtnSm    = new Font("Segoe UI", Font.PLAIN, 13);
    private final Font fontHistory  = new Font("Segoe UI", Font.PLAIN, 13);
    private final Font fontLabel    = new Font("Segoe UI", Font.BOLD, 11);

    public CalculatorFrame() {
        setTitle("Advanced Calculator");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout(0, 0));

        add(buildLeft(),   BorderLayout.WEST);
        add(buildRight(),  BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
        refreshHistory();
    }


    //ЛЕВАЯ ПАНЕЛЬ
    private JPanel buildLeft() {
        JPanel p = darkPanel();
        p.setLayout(new BorderLayout(0, 0));
        p.setPreferredSize(new Dimension(340, 680));
        p.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER_COLOR));

        //дисплей
        p.add(buildDisplay(), BorderLayout.NORTH);

        //табы: Обычный / Расширенный / Конвертер
        tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setBackground(BG_PANEL);
        tabs.setForeground(TEXT_MUTED);
        tabs.setFont(fontBtnSm);
        styleTab(tabs);

        tabs.addTab("Стандарт",   buildStandardButtons());
        tabs.addTab("Расширен",   buildScientificButtons());
        tabs.addTab("Конвертер",  buildConverterPanel());

        p.add(tabs, BorderLayout.CENTER);
        return p;
    }

    //Дисплей
    private JPanel buildDisplay() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(BG_DISPLAY);
        p.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                new EmptyBorder(16, 20, 16, 20)
        ));
        p.setPreferredSize(new Dimension(340, 110));

        expressionLabel = new JLabel(" ");
        expressionLabel.setFont(fontExpr);
        expressionLabel.setForeground(TEXT_MUTED);
        expressionLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        displayLabel = new JLabel("0");
        displayLabel.setFont(fontDisplay);
        displayLabel.setForeground(TEXT_PRIMARY);
        displayLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        JPanel inner = darkPanel();
        inner.setBackground(BG_DISPLAY);
        inner.setLayout(new BorderLayout(0, 4));
        inner.add(expressionLabel, BorderLayout.NORTH);
        inner.add(displayLabel,    BorderLayout.CENTER);

        p.add(inner, BorderLayout.CENTER);
        return p;
    }

    // ── Стандартные кнопки ───────────────────────────────────────────────────
    private JPanel buildStandardButtons() {
        JPanel p = darkPanel();
        p.setLayout(new GridLayout(5, 4, 6, 6));
        p.setBorder(new EmptyBorder(10, 10, 10, 10));

        String[][] btns = {
                {"C",   "±",  "%",   "÷"},
                {"7",   "8",  "9",   "×"},
                {"4",   "5",  "6",   "−"},
                {"1",   "2",  "3",   "+"},
                {"0",   ".",  "⌫",  "="}
        };

        for (String[] row : btns)
            for (String lbl : row)
                p.add(makeBtn(lbl, classifyBtn(lbl)));

        return p;
    }

    // ── Расширенные кнопки ───────────────────────────────────────────────────
    private JPanel buildScientificButtons() {
        JPanel p = darkPanel();
        p.setLayout(new BorderLayout(0, 0));
        p.setBorder(new EmptyBorder(10, 10, 10, 10));

        // сверху — научные кнопки
        JPanel sci = darkPanel();
        sci.setLayout(new GridLayout(3, 4, 6, 6));

        String[] sciKeys = {
                "sin", "cos", "tan", "log",
                "ln",  "√",  "x²",  "xʸ",
                "π",   "e",  "1/x", "±"
        };
        for (String k : sciKeys) sci.add(makeBtn(k, BG_BTN_SCI));

        // снизу — стандартная сетка
        JPanel std = darkPanel();
        std.setLayout(new GridLayout(5, 4, 6, 6));
        String[][] btns = {
                {"C",   "%",  "(",   ")"},
                {"7",   "8",  "9",   "÷"},
                {"4",   "5",  "6",   "×"},
                {"1",   "2",  "3",   "−"},
                {"0",   ".",  "⌫",  "="}
        };
        for (String[] row : btns)
            for (String lbl : row)
                std.add(makeBtn(lbl, classifyBtn(lbl)));

        sci.setBorder(new EmptyBorder(0, 0, 8, 0));
        p.add(sci, BorderLayout.NORTH);
        p.add(std, BorderLayout.CENTER);
        return p;
    }

    // ── Конвертер ─────────────────────────────────────────────────────────────
    private JPanel buildConverterPanel() {
        JPanel p = darkPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(16, 16, 16, 16));

        convCategoryBox = new JComboBox<>(new String[]{"Длина", "Вес"});
        styleCombo(convCategoryBox);
        convCategoryBox.addActionListener(e -> updateConvUnits());

        convFromBox = new JComboBox<>(UnitConverter.LENGTH_UNITS);
        styleCombo(convFromBox);

        convToBox = new JComboBox<>(UnitConverter.LENGTH_UNITS);
        styleCombo(convToBox);
        convToBox.setSelectedIndex(1);

        convInput = new JTextArea("1");
        convInput.setFont(new Font("Segoe UI", Font.BOLD, 22));
        convInput.setBackground(BG_DISPLAY);
        convInput.setForeground(TEXT_PRIMARY);
        convInput.setCaretColor(TEXT_ACCENT);
        convInput.setBorder(new CompoundBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                new EmptyBorder(8, 12, 8, 12)
        ));
        convInput.setRows(1);
        convInput.setLineWrap(false);

        convResult = new JLabel("1000.0 км");
        convResult.setFont(new Font("Segoe UI", Font.BOLD, 22));
        convResult.setForeground(TEXT_ACCENT);

        JButton convertBtn = makeBtn("Конвертировать", ACCENT);
        convertBtn.addActionListener(e -> doConvert());

        p.add(sectionLabel("Категория"));
        p.add(pad(convCategoryBox, 0, 0, 10, 0));
        p.add(sectionLabel("Из"));
        p.add(pad(convFromBox, 0, 0, 10, 0));
        p.add(sectionLabel("В"));
        p.add(pad(convToBox, 0, 0, 10, 0));
        p.add(sectionLabel("Значение"));
        p.add(pad(convInput, 0, 0, 10, 0));
        p.add(pad(convertBtn, 0, 0, 14, 0));
        p.add(sectionLabel("Результат"));
        p.add(pad(convResult, 0, 0, 0, 0));

        return p;
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  ПРАВАЯ ПАНЕЛЬ — история
    // ═════════════════════════════════════════════════════════════════════════
    private JPanel buildRight() {
        JPanel p = darkPanel();
        p.setPreferredSize(new Dimension(280, 680));
        p.setLayout(new BorderLayout(0, 0));

        // заголовок
        JPanel header = darkPanel();
        header.setBackground(BG_PANEL);
        header.setLayout(new BorderLayout());
        header.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                new EmptyBorder(12, 16, 12, 16)
        ));

        JLabel title = new JLabel("История");
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.setForeground(TEXT_PRIMARY);

        JButton clearBtn = flatBtn("Очистить");
        clearBtn.setForeground(new Color(200, 80, 80));
        clearBtn.addActionListener(e -> { history.clear(); refreshHistory(); });

        header.add(title,    BorderLayout.WEST);
        header.add(clearBtn, BorderLayout.EAST);
        p.add(header, BorderLayout.NORTH);

        // список
        historyListPanel = darkPanel();
        historyListPanel.setBackground(BG_HISTORY);
        historyListPanel.setLayout(new BoxLayout(historyListPanel, BoxLayout.Y_AXIS));

        JScrollPane scroll = new JScrollPane(historyListPanel);
        scroll.setBackground(BG_HISTORY);
        scroll.getViewport().setBackground(BG_HISTORY);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        p.add(scroll, BorderLayout.CENTER);

        // подсказка
        JLabel hint = new JLabel("  Нажмите запись → вставить в калькулятор");
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hint.setForeground(TEXT_MUTED);
        hint.setBorder(new EmptyBorder(8, 8, 8, 8));
        p.add(hint, BorderLayout.SOUTH);

        return p;
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  ЛОГИКА КАЛЬКУЛЯТОРА
    // ═════════════════════════════════════════════════════════════════════════
    private void handleButton(String cmd) {
        try {
            switch (cmd) {
                case "0","1","2","3","4","5","6","7","8","9" -> appendDigit(cmd);
                case "."  -> appendDot();
                case "⌫"  -> backspace();
                case "C"  -> clear();
                case "±"  -> negate();
                case "%"  -> percent();
                case "+","−","×","÷" -> setOperator(cmd);
                case "="  -> calculate();
                case "π"  -> setDisplay(engine.formatResult(Math.PI));
                case "e"  -> setDisplay(engine.formatResult(Math.E));
                case "sin","cos","tan","log","ln","√","1/x","x²" -> applyUnary(cmd);
                case "xʸ" -> setOperator("xʸ");
                default   -> {}
            }
        } catch (Exception ex) {
            displayLabel.setText("Ошибка");
            expressionLabel.setText(ex.getMessage() != null ? ex.getMessage() : "");
            newInput = true;
        }
    }

    private void appendDigit(String d) {
        if (newInput || justCalculated) {
            displayLabel.setText(d);
            newInput = false;
            justCalculated = false;
        } else {
            String cur = displayLabel.getText();
            displayLabel.setText("0".equals(cur) ? d : cur + d);
        }
    }

    private void appendDot() {
        if (newInput) { displayLabel.setText("0."); newInput = false; return; }
        if (!displayLabel.getText().contains("."))
            displayLabel.setText(displayLabel.getText() + ".");
    }

    private void backspace() {
        String cur = displayLabel.getText();
        if (cur.length() <= 1 || (cur.startsWith("-") && cur.length() == 2))
            displayLabel.setText("0");
        else
            displayLabel.setText(cur.substring(0, cur.length() - 1));
    }

    private void clear() {
        displayLabel.setText("0");
        expressionLabel.setText(" ");
        currentOp = "";
        firstOperand = 0;
        newInput = true;
        justCalculated = false;
    }

    private void negate() {
        double v = currentValue();
        setDisplay(engine.formatResult(-v));
    }

    private void percent() {
        double v = currentValue() / 100.0;
        setDisplay(engine.formatResult(v));
    }

    private void setOperator(String op) {
        firstOperand = currentValue();
        currentOp = op;
        expressionLabel.setText(engine.formatResult(firstOperand) + " " + op);
        newInput = true;
        justCalculated = false;
    }

    private void calculate() {
        if (currentOp.isEmpty()) return;
        double second = currentValue();
        String expr   = engine.formatResult(firstOperand) + " " + currentOp + " " + engine.formatResult(second);
        double result = switch (currentOp) {
            case "xʸ" -> engine.pow(firstOperand, second);
            default   -> engine.evaluate(firstOperand, currentOp, second);
        };
        String res = engine.formatResult(result);
        expressionLabel.setText(expr + " =");
        displayLabel.setText(res);
        history.add(expr, res);
        refreshHistory();
        currentOp = "";
        firstOperand = result;
        newInput = true;
        justCalculated = true;
    }

    private void applyUnary(String fn) {
        double v = currentValue();
        double r = switch (fn) {
            case "sin" -> engine.sin(v);
            case "cos" -> engine.cos(v);
            case "tan" -> engine.tan(v);
            case "log" -> engine.log10(v);
            case "ln"  -> engine.ln(v);
            case "√"   -> engine.sqrt(v);
            case "1/x" -> { if (v == 0) throw new ArithmeticException("1/0 не определено"); yield 1.0 / v; }
            case "x²"  -> v * v;
            default    -> v;
        };
        String expr = fn + "(" + engine.formatResult(v) + ")";
        String res  = engine.formatResult(r);
        expressionLabel.setText(expr + " =");
        displayLabel.setText(res);
        history.add(expr, res);
        refreshHistory();
        newInput = true;
        justCalculated = true;
    }

    private double currentValue() {
        try { return Double.parseDouble(displayLabel.getText()); }
        catch (NumberFormatException e) { throw new ArithmeticException("Ошибка ввода"); }
    }

    private void setDisplay(String s) {
        displayLabel.setText(s);
        newInput = true;
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  ИСТОРИЯ
    // ═════════════════════════════════════════════════════════════════════════
    private void refreshHistory() {
        historyListPanel.removeAll();
        List<HistoryEntry> entries = history.getEntries();

        if (entries.isEmpty()) {
            JLabel empty = new JLabel("  Нет записей");
            empty.setFont(fontHistory);
            empty.setForeground(TEXT_MUTED);
            empty.setBorder(new EmptyBorder(16, 0, 0, 0));
            historyListPanel.add(empty);
        }

        for (HistoryEntry e : entries) {
            JPanel item = new JPanel(new BorderLayout());
            item.setBackground(BG_HIST_ITEM);
            item.setBorder(new CompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                    new EmptyBorder(10, 14, 10, 14)
            ));
            item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
            item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

            JLabel exprLbl = new JLabel(e.getExpression());
            exprLbl.setFont(fontHistory);
            exprLbl.setForeground(TEXT_MUTED);

            JLabel resLbl = new JLabel("= " + e.getResult());
            resLbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
            resLbl.setForeground(TEXT_ACCENT);

            item.add(exprLbl, BorderLayout.NORTH);
            item.add(resLbl,  BorderLayout.CENTER);

            // нажатие — вставить результат в дисплей
            item.addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent ev) {
                    displayLabel.setText(e.getResult());
                    expressionLabel.setText(e.getExpression() + " =");
                    newInput = true;
                    tabs.setSelectedIndex(0);
                }
                @Override public void mouseEntered(MouseEvent ev) {
                    item.setBackground(new Color(40, 50, 68));
                }
                @Override public void mouseExited(MouseEvent ev) {
                    item.setBackground(BG_HIST_ITEM);
                }
            });

            historyListPanel.add(item);
        }

        historyListPanel.revalidate();
        historyListPanel.repaint();
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  КОНВЕРТЕР
    // ═════════════════════════════════════════════════════════════════════════
    private void updateConvUnits() {
        int cat = convCategoryBox.getSelectedIndex();
        String[] units = (cat == 0) ? UnitConverter.LENGTH_UNITS : UnitConverter.WEIGHT_UNITS;
        convFromBox.setModel(new DefaultComboBoxModel<>(units));
        convToBox.setModel(new DefaultComboBoxModel<>(units));
        convToBox.setSelectedIndex(1);
        convResult.setText("—");
    }

    private void doConvert() {
        try {
            double val = Double.parseDouble(convInput.getText().trim());
            UnitConverter.Category cat = (convCategoryBox.getSelectedIndex() == 0)
                    ? UnitConverter.Category.LENGTH : UnitConverter.Category.WEIGHT;
            double res = conv.convert(cat, val, convFromBox.getSelectedIndex(), convToBox.getSelectedIndex());
            convResult.setText(engine.formatResult(res) + " " + convToBox.getSelectedItem());
        } catch (NumberFormatException e) {
            convResult.setText("Ошибка ввода");
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  ФАБРИКИ КОМПОНЕНТОВ
    // ═════════════════════════════════════════════════════════════════════════
    private Color classifyBtn(String lbl) {
        return switch (lbl) {
            case "=" -> BG_BTN_EQ;
            case "+","−","×","÷" -> BG_BTN_OP;
            case "C" -> BG_BTN_CLR;
            default  -> BG_BTN;
        };
    }

    private JButton makeBtn(String label, Color bg) {
        JButton btn = new JButton(label) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? bg.darker()
                        : getModel().isRollover() ? bg.brighter() : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(label.length() > 2 ? fontBtnSm : fontBtn);
        btn.setForeground(TEXT_PRIMARY);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> handleButton(label));
        return btn;
    }

    private JButton flatBtn(String label) {
        JButton b = new JButton(label);
        b.setFont(fontBtnSm);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setForeground(TEXT_MUTED);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JPanel darkPanel() {
        JPanel p = new JPanel();
        p.setBackground(BG_PANEL);
        return p;
    }

    private void styleCombo(JComboBox<String> cb) {
        cb.setBackground(BG_DISPLAY);
        cb.setForeground(TEXT_PRIMARY);
        cb.setFont(fontBtnSm);
        cb.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        cb.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        cb.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void styleTab(JTabbedPane tp) {
        tp.setForeground(TEXT_MUTED);
        tp.setUI(new javax.swing.plaf.basic.BasicTabbedPaneUI() {
            @Override protected void installDefaults() {
                super.installDefaults();
                highlight = BG_PANEL;
                lightHighlight = BG_PANEL;
                shadow = BORDER_COLOR;
                darkShadow = BORDER_COLOR;
                focus = ACCENT;
            }
        });
    }

    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text.toUpperCase());
        l.setFont(fontLabel);
        l.setForeground(TEXT_MUTED);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setBorder(new EmptyBorder(0, 0, 4, 0));
        return l;
    }

    private Component pad(Component c, int top, int left, int bottom, int right) {
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(BG_PANEL);
        wrap.add(c, BorderLayout.CENTER);
        wrap.setBorder(new EmptyBorder(top, left, bottom, right));
        wrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, wrap.getPreferredSize().height + top + bottom));
        wrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        return wrap;
    }
}