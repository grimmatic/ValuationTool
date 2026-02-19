package com.tabip.valuationtool;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;

public class ValuationController {

    @FXML private TextField input1;
    @FXML private TextField input2;
    @FXML private TextField input3;
    @FXML private TextField input4;
    @FXML private TextField input5;

    @FXML private Label label1;
    @FXML private Label label2;
    @FXML private Label label3;
    @FXML private Label label4;
    @FXML private Label label5;

    @FXML private Label resultValue1;
    @FXML private Label resultNote1;
    @FXML private Label resultValue2;
    @FXML private Label resultNote2;
    @FXML private Label resultValue3;
    @FXML private Label resultNote3;

    @FXML private Label resultLabel1;
    @FXML private Label resultLabel2;
    @FXML private Label resultLabel3;

    @FXML private Label subtitleLabel;
    @FXML private Label sectionInputsLabel;

    @FXML private Button clearButton;
    @FXML private Button calcButton;
    @FXML private ToggleButton langToggle;

    private boolean isEnglish = false;

    @FXML
    public void initialize() {
        applyLanguage();
    }

    @FXML
    protected void onLanguageToggle() {
        isEnglish = langToggle.isSelected();
        langToggle.setText(isEnglish ? "🌐 TR" : "🌐 EN");
        applyLanguage();
    }

    private void applyLanguage() {
        if (isEnglish) {
            applyEnglish();
        } else {
            applyTurkish();
        }
    }

    private void applyTurkish() {
        subtitleLabel.setText("DCF Değerleme Hesaplama Aracı");
        sectionInputsLabel.setText("GİRDİLER");

        label1.setText("İndirgeme Oranı (%)");
        label2.setText("Başlangıç Nakit Akışı");
        label3.setText("İlk 5 Yıl Büyüme Oranı (%)");
        label4.setText("İkinci 5 Yıl Büyüme Oranı (%)");
        label5.setText("Terminal Büyüme Oranı (%)");

        input1.setPromptText("Örn: 10");
        input2.setPromptText("Örn: 100000");
        input3.setPromptText("Örn: 15");
        input4.setPromptText("Örn: 10");
        input5.setPromptText("Örn: 3");

        clearButton.setText("Temizle");
        calcButton.setText("Hesapla →");

        resultLabel1.setText("10 YILLIK TOPLAM DEĞER");
        resultLabel2.setText("TERMİNAL DEĞER");
        resultLabel3.setText("TOPLAM DEĞERLEME");

        resetResultPlaceholders();
    }

    private void applyEnglish() {
        subtitleLabel.setText("DCF Valuation Calculator");
        sectionInputsLabel.setText("INPUTS");

        label1.setText("Discount Rate (%)");
        label2.setText("Initial Cash Flow");
        label3.setText("First 5-Year Growth Rate (%)");
        label4.setText("Second 5-Year Growth Rate (%)");
        label5.setText("Terminal Growth Rate (%)");

        input1.setPromptText("e.g. 10");
        input2.setPromptText("e.g. 100000");
        input3.setPromptText("e.g. 15");
        input4.setPromptText("e.g. 10");
        input5.setPromptText("e.g. 3");

        clearButton.setText("Clear");
        calcButton.setText("Calculate →");

        resultLabel1.setText("10-YEAR TOTAL VALUE");
        resultLabel2.setText("TERMINAL VALUE");
        resultLabel3.setText("TOTAL VALUATION");

        resetResultPlaceholders();
    }

    @FXML
    protected void onCalculateClick() {
        try {
            double discountRate   = parseField(input1, fieldName("Discount Rate",   "İndirgeme Oranı"))   / 100.0;
            double initialCashFlow = parseField(input2, fieldName("Initial Cash Flow", "Başlangıç Nakit Akışı"));
            double growthRate1    = parseField(input3, fieldName("First 5-Year Growth Rate",  "İlk 5 Yıl Büyüme Oranı"))  / 100.0;
            double growthRate2    = parseField(input4, fieldName("Second 5-Year Growth Rate", "İkinci 5 Yıl Büyüme Oranı")) / 100.0;
            double terminalGrowth = parseField(input5, fieldName("Terminal Growth Rate",       "Terminal Büyüme Oranı"))      / 100.0;

            CashFlowResult dcfResult = calcDcf10Year(initialCashFlow, discountRate, growthRate1, growthRate2);
            setResultSuccess(resultValue1, resultNote1, dcfResult.totalValue,
                    isEnglish ? "10-year cash flows only." : "Sadece 10 yıllık nakit akışları.");

            double terminalValue = calcTerminalValue(dcfResult.lastYearCashFlow, discountRate, terminalGrowth);
            setResultSuccess(resultValue2, resultNote2, terminalValue,
                    isEnglish ? "Terminal value from year 11 to infinity." : "11. yıldan sonsuza terminal değer.");

            double totalValuation = calcTotalValuation(initialCashFlow, discountRate, growthRate1, growthRate2, terminalValue);
            setResultSuccess(resultValue3, resultNote3, totalValuation,
                    isEnglish ? "10-year cash flows + discounted terminal value." : "10 yıllık nakit akışları + indirgenmiş terminal değer.");

        } catch (IllegalArgumentException e) {
            showError(resultValue1, resultNote1, e.getMessage());
            showError(resultValue2, resultNote2, e.getMessage());
            showError(resultValue3, resultNote3, e.getMessage());
        }
    }

    @FXML
    protected void onClearClick() {
        input1.clear();
        input2.clear();
        input3.clear();
        input4.clear();
        input5.clear();
        resetResultPlaceholders();
        input1.requestFocus();
    }

    private void resetResultPlaceholders() {
        String waiting = isEnglish ? "Waiting for calculation..." : "Hesaplama bekleniyor...";
        resetResult(resultValue1, resultNote1, waiting);
        resetResult(resultValue2, resultNote2, waiting);
        resetResult(resultValue3, resultNote3, waiting);
    }

    private void resetResult(Label valueLabel, Label noteLabel, String noteText) {
        valueLabel.setText("—");
        valueLabel.getStyleClass().removeAll("result-value");
        if (!valueLabel.getStyleClass().contains("result-placeholder"))
            valueLabel.getStyleClass().add("result-placeholder");
        noteLabel.setText(noteText);
    }

    private void setResultSuccess(Label valueLabel, Label noteLabel, double value, String note) {
        valueLabel.setText(String.format("$%,.2f", value));
        valueLabel.getStyleClass().removeAll("result-placeholder");
        if (!valueLabel.getStyleClass().contains("result-value"))
            valueLabel.getStyleClass().add("result-value");
        noteLabel.setText(note);
    }

    private void showError(Label valueLabel, Label noteLabel, String message) {
        valueLabel.setText(isEnglish ? "Error" : "Hata");
        valueLabel.getStyleClass().removeAll("result-value");
        if (!valueLabel.getStyleClass().contains("result-placeholder"))
            valueLabel.getStyleClass().add("result-placeholder");
        noteLabel.setText("⚠ " + message);
    }

    private String fieldName(String english, String turkish) {
        return isEnglish ? english : turkish;
    }

    private double parseField(TextField field, String fieldName) {
        String text = field.getText().trim().replace(",", ".");
        if (text.isEmpty()) {
            throw new IllegalArgumentException(
                    isEnglish
                            ? fieldName + " cannot be empty."
                            : fieldName + " boş bırakılamaz."
            );
        }
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    isEnglish
                            ? "Please enter a valid number for " + fieldName + "."
                            : fieldName + " için geçerli bir sayı giriniz."
            );
        }
    }

    private CashFlowResult calcDcf10Year(double initialCashFlow, double discountRate,
                                         double growthRate1, double growthRate2) {
        double totalPresentValue = 0.0;
        double cashFlow = initialCashFlow;

        for (int year = 1; year <= 5; year++) {
            cashFlow *= (1 + growthRate1);
            totalPresentValue += cashFlow / Math.pow(1 + discountRate, year);
        }

        for (int year = 6; year <= 10; year++) {
            cashFlow *= (1 + growthRate2);
            totalPresentValue += cashFlow / Math.pow(1 + discountRate, year);
        }

        return new CashFlowResult(totalPresentValue, cashFlow);
    }

    private double calcTerminalValue(double cashFlow10, double discountRate, double terminalGrowth) {
        if (discountRate <= terminalGrowth) {
            throw new IllegalArgumentException(
                    isEnglish
                            ? "Discount rate (%.2f%%) must be greater than terminal growth rate (%.2f%%)."
                            .formatted(discountRate * 100, terminalGrowth * 100)
                            : "İndirgeme oranı (%.2f%%) terminal büyüme oranından (%.2f%%) büyük olmalı!"
                            .formatted(discountRate * 100, terminalGrowth * 100)
            );
        }

        double cashFlow11 = cashFlow10 * (1 + terminalGrowth);
        return cashFlow11 / (discountRate - terminalGrowth);
    }

    private double calcTotalValuation(double initialCashFlow, double discountRate,
                                      double growthRate1, double growthRate2, double terminalValue) {
        double totalPresentValue = 0.0;
        double cashFlow = initialCashFlow;

        for (int year = 1; year <= 5; year++) {
            cashFlow *= (1 + growthRate1);
            totalPresentValue += cashFlow / Math.pow(1 + discountRate, year);
        }

        for (int year = 6; year <= 9; year++) {
            cashFlow *= (1 + growthRate2);
            totalPresentValue += cashFlow / Math.pow(1 + discountRate, year);
        }

        cashFlow *= (1 + growthRate2);
        totalPresentValue += (cashFlow + terminalValue) / Math.pow(1 + discountRate, 10);

        return totalPresentValue;
    }

    private static class CashFlowResult {
        final double totalValue;
        final double lastYearCashFlow;

        CashFlowResult(double totalValue, double lastYearCashFlow) {
            this.totalValue = totalValue;
            this.lastYearCashFlow = lastYearCashFlow;
        }
    }
}
