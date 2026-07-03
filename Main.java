import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final TaxCalculator taxCalculator = new TaxCalculator();
    private static final FileManager fileManager = new FileManager();

    private static double lastGrossIncome;
    private static double lastOtherDeductions;
    private static double lastStandardDeduction;
    private static double lastTaxableIncome;
    private static double lastOldTax;
    private static double lastNewTax;
    private static double lastNetTax;
    private static String lastRecommendedRegime = "";
    private static String lastTimestamp = "";
    private static boolean hasLastCalculation;

    public static void main(String[] args) {
        while (true) {
            displayMenu();
            int choice = readMenuChoice();

            switch (choice) {
                case 1 -> calculateOldRegimeTax();
                case 2 -> calculateNewRegimeTax();
                case 3 -> compareBothRegimes();
                case 4 -> saveLastCalculation();
                case 5 -> {
                    fileManager.viewRecords();
                    pause();
                }
                case 6 -> {
                    System.out.println("Thank you for using Income Tax Slab Computation Engine.");
                    return;
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    // Displays the main calculator menu.
    private static void displayMenu() {
        clearScreen();
        printLine();
        System.out.println("      INCOME TAX SLAB ENGINE");
        printLine();
        System.out.println("1. Calculate Old Regime");
        System.out.println();
        System.out.println("2. Calculate New Regime");
        System.out.println();
        System.out.println("3. Compare Both Regimes");
        System.out.println();
        System.out.println("4. Save Last Result");
        System.out.println();
        System.out.println("5. View Saved Results");
        System.out.println();
        System.out.println("6. Exit");
        System.out.println();
        System.out.print("Enter Choice: ");
    }

    // Reads a valid menu choice.
    private static int readMenuChoice() {
        while (true) {
            String input = scanner.nextLine().trim();
            try {
                int choice = Integer.parseInt(input);
                if (choice >= 1 && choice <= 6) {
                    return choice;
                }
            } catch (NumberFormatException ignored) {
            }

            System.out.print("Enter a valid choice (1-6): ");
        }
    }

    // Handles old-regime tax calculation.
    private static void calculateOldRegimeTax() {
        double[] inputs = readTaxInputs();
        double[] result = taxCalculator.calculateOldTax(inputs[0], inputs[2], inputs[1], inputs[3]);
        printReport(inputs[0], inputs[1], inputs[2], result[0], result[1], result[2], result[3], result[4], result[5]);
        storeLastCalculation(inputs, result, result, "Old Regime", result[5]);
        pause();
    }

    // Handles new-regime tax calculation.
    private static void calculateNewRegimeTax() {
        double[] inputs = readTaxInputs();
        double[] result = taxCalculator.calculateNewTax(inputs[0], inputs[2], inputs[1], inputs[3]);
        printReport(inputs[0], inputs[1], inputs[2], result[0], result[1], result[2], result[3], result[4], result[5]);
        storeLastCalculation(inputs, result, result, "New Regime", result[5]);
        pause();
    }

    // Compares both regimes and prints the recommendation.
    private static void compareBothRegimes() {
        double[] inputs = readTaxInputs();
        double[] oldResult = taxCalculator.calculateOldTax(inputs[0], inputs[2], inputs[1], inputs[3]);
        double[] newResult = taxCalculator.calculateNewTax(inputs[0], inputs[2], inputs[1], inputs[3]);
        String recommendedRegime = taxCalculator.compareRegimes(oldResult[5], newResult[5]);
        double savings = Math.abs(oldResult[5] - newResult[5]);
        double finalTax = "Old Regime".equals(recommendedRegime) ? oldResult[5] : newResult[5];

        printComparison(inputs[0], inputs[1], inputs[2], oldResult, newResult, recommendedRegime, savings);
        storeLastCalculation(inputs, oldResult, newResult, recommendedRegime, finalTax);
        pause();
    }

    // Saves the last calculation to the CSV file.
    private static void saveLastCalculation() {
        if (!hasLastCalculation) {
            System.out.println("No calculation available. Please calculate tax first.");
        } else {
            fileManager.saveRecord(lastTimestamp, lastGrossIncome, lastOtherDeductions, lastStandardDeduction,
                    lastTaxableIncome, lastOldTax, lastNewTax, lastRecommendedRegime, lastNetTax);
            System.out.println("Last calculation saved successfully.");
        }
        pause();
    }

    // Reads the required calculator inputs.
    private static double[] readTaxInputs() {
        double grossIncome = readNonNegativeAmount("Gross Annual Income: ");
        double otherDeductions = readNonNegativeAmount("Other Deductions: ");
        double standardDeduction = readNonNegativeAmount("Standard Deduction: ");
        double rebateThreshold = readNonNegativeAmount("Rebate Threshold: ");
        return new double[] { grossIncome, otherDeductions, standardDeduction, rebateThreshold };
    }

    // Reads a non-negative number.
    private static double readNonNegativeAmount(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();

            try {
                double value = Double.parseDouble(input);
                if (value >= 0) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
            }

            System.out.println("Please enter a valid non-negative number.");
        }
    }

    // Prints one tax report.
    private static void printReport(double grossIncome, double otherDeductions, double standardDeduction,
                                    double taxableIncome, double grossTax, double rebate, double taxAfterRebate,
                                    double cess, double netTax) {
        printLine();
        System.out.println("INCOME TAX REPORT");
        printLine();
        System.out.println("Gross Income        : " + formatCurrency(grossIncome));
        System.out.println("Other Deductions    : " + formatCurrency(otherDeductions));
        System.out.println("Standard Deduction  : " + formatCurrency(standardDeduction));
        System.out.println("Taxable Income      : " + formatCurrency(taxableIncome));
        System.out.println("Gross Tax           : " + formatCurrency(grossTax));
        System.out.println("Rebate              : " + formatCurrency(rebate));
        System.out.println("Tax After Rebate    : " + formatCurrency(taxAfterRebate));
        System.out.println("Health & Education Cess : " + formatCurrency(cess));
        System.out.println("Net Tax             : " + formatCurrency(netTax));
        printLine();
    }

    // Prints the comparison report.
    private static void printComparison(double grossIncome, double otherDeductions, double standardDeduction,
                                        double[] oldResult, double[] newResult, String recommendedRegime, double savings) {
        printLine();
        System.out.println("OLD REGIME");
        printLine();
        System.out.println("Gross Income        : " + formatCurrency(grossIncome));
        System.out.println("Other Deductions    : " + formatCurrency(otherDeductions));
        System.out.println("Standard Deduction  : " + formatCurrency(standardDeduction));
        System.out.println("Taxable Income      : " + formatCurrency(oldResult[0]));
        System.out.println("Gross Tax           : " + formatCurrency(oldResult[1]));
        System.out.println("Rebate              : " + formatCurrency(oldResult[2]));
        System.out.println("Tax After Rebate    : " + formatCurrency(oldResult[3]));
        System.out.println("Cess                : " + formatCurrency(oldResult[4]));
        System.out.println("Net Tax             : " + formatCurrency(oldResult[5]));
        System.out.println();
        printLine();
        System.out.println("NEW REGIME");
        printLine();
        System.out.println("Gross Income        : " + formatCurrency(grossIncome));
        System.out.println("Other Deductions    : " + formatCurrency(otherDeductions));
        System.out.println("Standard Deduction  : " + formatCurrency(standardDeduction));
        System.out.println("Taxable Income      : " + formatCurrency(newResult[0]));
        System.out.println("Gross Tax           : " + formatCurrency(newResult[1]));
        System.out.println("Rebate              : " + formatCurrency(newResult[2]));
        System.out.println("Tax After Rebate    : " + formatCurrency(newResult[3]));
        System.out.println("Cess                : " + formatCurrency(newResult[4]));
        System.out.println("Net Tax             : " + formatCurrency(newResult[5]));
        System.out.println();
        printLine();
        System.out.println("RECOMMENDATION");
        printLine();
        System.out.println("Recommended Regime : " + recommendedRegime);
        System.out.println("Savings             : " + formatCurrency(savings));
        printLine();
    }

    // Stores the latest calculation so it can be saved later.
    private static void storeLastCalculation(double[] inputs, double[] oldResult, double[] newResult,
                                             String recommendedRegime, double finalTax) {
        lastTimestamp = java.time.LocalDateTime.now().toString();
        lastGrossIncome = inputs[0];
        lastOtherDeductions = inputs[1];
        lastStandardDeduction = inputs[2];
        lastTaxableIncome = oldResult[0];
        lastOldTax = oldResult[5];
        lastNewTax = newResult[5];
        lastRecommendedRegime = recommendedRegime;
        lastNetTax = finalTax;
        hasLastCalculation = true;
    }

    // Formats money values.
    private static String formatCurrency(double value) {
        return String.format("Rs. %,.0f", value);
    }

    // Prints a separator line.
    private static void printLine() {
        System.out.println("==========================================");
    }

    // Pauses for the user.
    private static void pause() {
        System.out.print("Press Enter to continue...");
        scanner.nextLine();
    }

    // Clears the console area.
    private static void clearScreen() {
        for (int index = 0; index < 25; index++) {
            System.out.println();
        }
    }
}