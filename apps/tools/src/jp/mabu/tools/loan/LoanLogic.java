package jp.mabu.tools.loan;

// 📌 ローン返済の計算（元利均等）
public final class LoanLogic {
    private LoanLogic() {
    }

    // 💡 毎月の返済額
    public static double monthlyPayment(double principal, double annualRate,
                                        int years) {
        int months = years * 12;
        if (principal <= 0 || months <= 0) {
            return 0;
        }
        double monthlyRate = annualRate / 100.0 / 12.0;
        if (monthlyRate == 0) {
            return principal / months;
        }
        double factor = Math.pow(1 + monthlyRate, months);
        return principal * monthlyRate * factor / (factor - 1);
    }

    // 💡 指定月数を返したあとの残高
    public static double balanceAfter(double principal, double annualRate,
                                      int years, int paidMonths) {
        double monthlyRate = annualRate / 100.0 / 12.0;
        double payment = monthlyPayment(principal, annualRate, years);
        double balance = principal;
        for (int i = 0; i < paidMonths && balance > 0; i++) {
            balance = balance * (1 + monthlyRate) - payment;
        }
        return Math.max(0, balance);
    }
}
