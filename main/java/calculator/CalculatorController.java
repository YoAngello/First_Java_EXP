package calculator;
//я нашел ублюдскую тему тут все переменные красным отображаются а я сижу и думаю где тут ошибка то
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;

public class CalculatorController {

    @FXML
    private VBox root;

    @FXML
    private TextField display;

    private double firstOperand = 0;
    private String pendingOperator = "";
    private boolean startNewNumber = true;
    private boolean errorState = false;

    @FXML
    public void initialize() {
        // Перехватываем нажатия клавиатуры на уровне всего окна
        root.addEventFilter(KeyEvent.KEY_TYPED, this::handleKeyTyped);
        root.addEventFilter(KeyEvent.KEY_PRESSED, this::handleKeyPressed);
    }

    @FXML
    private void onDigitClick(ActionEvent event) {
        String digit = ((Button) event.getSource()).getText();
        inputDigit(digit);
    }

    @FXML
    private void onDotClick() {
        inputDot();
    }

    @FXML
    private void onOperatorClick(ActionEvent event) {
        String op = ((Button) event.getSource()).getText();
        inputOperator(op);
    }

    @FXML
    private void onEqualsClick() {
        calculateResult();
    }

    @FXML
    private void onClearClick() {
        resetAll();
    }

    @FXML
    private void onNegateClick() {
        if (errorState) return;
        String current = display.getText();
        if (current.equals("0") || current.equals("0.")) return;

        if (current.startsWith("-")) {
            display.setText(current.substring(1));
        } else {
            display.setText("-" + current);
        }
    }

    @FXML
    private void onBackspaceClick() {
        if (errorState || startNewNumber) return;
        String current = display.getText();
        if (current.length() <= 1 || (current.length() == 2 && current.startsWith("-"))) {
            display.setText("0");
            startNewNumber = true;
        } else {
            display.setText(current.substring(0, current.length() - 1));
        }
    }

    // --- Основная логика ввода с защитой от ошибок ---

    private void inputDigit(String digit) {
        if (errorState) resetAll();

        if (startNewNumber) {
            display.setText(digit);
            startNewNumber = false;
        } else {
            String current = display.getText();
            if (current.equals("0")) {
                display.setText(digit);
            } else if (current.equals("-0")) {
                display.setText("-" + digit);
            } else {
                display.setText(current + digit);
            }
        }
    }

    private void inputDot() {
        if (errorState) resetAll();

        if (startNewNumber) {
            display.setText("0.");
            startNewNumber = false;
        } else if (!display.getText().contains(".")) {
            display.setText(display.getText() + ".");
        }
    }

    private void inputOperator(String op) {
        if (errorState) resetAll();

        // Поддержка ввода отрицательного числа в самом начале (нажали '-' до ввода цифр)
        if (op.equals("-") && pendingOperator.isEmpty() && startNewNumber && display.getText().equals("0")) {
            display.setText("-0");
            startNewNumber = false;
            return;
        }

        // Последовательное вычисление, если уже введено второе число
        if (!pendingOperator.isEmpty() && !startNewNumber) {
            calculateResult();
            if (errorState) return;
        }

        firstOperand = Double.parseDouble(display.getText());
        pendingOperator = op;
        startNewNumber = true;
    }

    private void calculateResult() {
        if (errorState || pendingOperator.isEmpty()) return;

        double secondOperand = Double.parseDouble(display.getText());
        double result;

        switch (pendingOperator) {
            case "+" -> result = firstOperand + secondOperand;
            case "-" -> result = firstOperand - secondOperand;
            case "*" -> result = firstOperand * secondOperand;
            case "/" -> {
                if (secondOperand == 0) {
                    display.setText("Ошибка: деление на 0");
                    errorState = true;
                    pendingOperator = "";
                    return;
                }
                result = firstOperand / secondOperand;
            }
            default -> {
                return;
            }
        }

        display.setText(formatNumber(result));
        firstOperand = result;
        pendingOperator = "";
        startNewNumber = true;
    }

    private void resetAll() {
        firstOperand = 0;
        pendingOperator = "";
        startNewNumber = true;
        errorState = false;
        display.setText("0");
    }

    private String formatNumber(double value) {
        if (value == (long) value) {
            return String.format("%d", (long) value);
        }
        //убираем нули
        return String.valueOf(value);
    }

    //Обработка клавиатуры

    private void handleKeyTyped(KeyEvent event) {
        String ch = event.getCharacter();
        if (ch == null || ch.isEmpty()) return;

        if (ch.matches("[0-9]")) {
            inputDigit(ch);
        } else if (ch.equals(".") || ch.equals(",")) {
            inputDot();
        } else if (ch.equals("+") || ch.equals("-") || ch.equals("*") || ch.equals("/")) {
            inputOperator(ch);
        } else if (ch.equals("=")) {
            calculateResult();
        }
        event.consume();
    }

    private void handleKeyPressed(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            calculateResult();
            event.consume();
        } else if (event.getCode() == KeyCode.BACK_SPACE) {
            onBackspaceClick();
            event.consume();
        } else if (event.getCode() == KeyCode.ESCAPE) {
            resetAll();
            event.consume();
        }
    }
}
