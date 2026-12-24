import jp.mabu.calc.CalcLogic;
import jp.mabu.devtools.DevLogic;
import jp.mabu.habit.HabitLogic;
import jp.mabu.lottery.LotteryLogic;
import jp.mabu.memo.MemoLogic;
import jp.mabu.money.MoneyLogic;
import jp.mabu.countdown.CountdownLogic;
import jp.mabu.disaster.DisasterLogic;
import jp.mabu.flashcard.FlashcardLogic;
import jp.mabu.cooking.CookingLogic;
import jp.mabu.health.HealthLogic;
import jp.mabu.moon.MoonLogic;
import jp.mabu.reversi.ReversiLogic;
import jp.mabu.worklog.WorklogLogic;
import jp.mabu.probability.ProbabilityLogic;
import jp.mabu.reading.ReadingLogic;
import jp.mabu.train.TrainLogic;
import jp.mabu.palette.PaletteLogic;
import jp.mabu.text.TextLogic;
import jp.mabu.sudoku.SudokuLogic;
import jp.mabu.minesweeper.MinesweeperLogic;
import jp.mabu.loan.LoanLogic;
import jp.mabu.barcode.BarcodeLogic;
import jp.mabu.morse.MorseLogic;
import jp.mabu.constellation.ConstellationLogic;

import java.time.LocalTime;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;

// 🧪 純粋ロジックのテスト
public class TestMain {
    private static int passed = 0;

    private static void check(String name, boolean condition) {
        if (!condition) {
            throw new AssertionError("FAILED: " + name);
        }
        passed++;
        System.out.println("ok - " + name);
    }

    public static void main(String[] args) throws Exception {
        // 💡 Snowflake（夜凪ギルドIDは2025年作成のはず）
        String snow = DevLogic.snowflake("1548977830493163523");
        check("snowflake has JST", snow.contains("日本時間"));
        check("snowflake worker range", snow.contains("ワーカーID:"));

        // 💡 Unix時刻
        check("unix seconds", DevLogic.unixToDate("0").contains("1970-01-01 09:00:00"));
        check("unix millis", DevLogic.unixToDate("0").contains("ミリ秒: 0"));

        // 💡 JSON
        check("json pretty", DevLogic.jsonPretty("{\"a\":[1,2],\"b\":\"x,y\"}")
                .contains("\"a\": [\n"));
        check("json string kept", DevLogic.jsonPretty("{\"b\":\"x,y\"}")
                .contains("\"x,y\""));
        check("json minify", DevLogic.jsonMinify("{ \"a\" : 1 }").equals("{\"a\":1}"));
        check("json empty object", DevLogic.jsonPretty("{}").equals("{}"));

        // 💡 Base64・URL
        check("base64 roundtrip",
                DevLogic.base64Decode(DevLogic.base64Encode("まぶ")).equals("まぶ"));
        check("url roundtrip",
                DevLogic.urlDecode(DevLogic.urlEncode("a b&c")).equals("a b&c"));

        // 💡 ハッシュ・パスワード・色・文字数
        check("sha256 empty", DevLogic.hash("SHA-256", "")
                .startsWith("e3b0c44298fc1c149afbf4c8996fb924"));
        check("password length", DevLogic.password(20, true).length() == 20);
        check("color hex", DevLogic.colorInfo("#5eead4").contains("#5EEAD4"));
        check("color short", DevLogic.colorInfo("#fff").contains("rgb(255, 255, 255)"));
        check("text stats", DevLogic.textStats("あいう").contains("文字数: 3"));

        // 💡 計算
        check("tax included", CalcLogic.taxIncluded(1000, 0.10).contains("1,100円"));
        check("tax excluded", CalcLogic.taxExcluded(1100, 0.10).contains("1,000円"));
        check("split round", CalcLogic.split(10000, 3, true).contains("3,400円"));
        check("split exact", CalcLogic.split(9000, 3, false).contains("3,000円"));
        check("discount", CalcLogic.discount(2000, 30).contains("1,400円"));
        check("convert km", CalcLogic.convert(0, 1.5).startsWith("1,500"));
        check("convert temp", CalcLogic.convert(4, 100).startsWith("212"));
        check("days", CalcLogic.daysBetween("2026-12-24", "2027-01-01")
                .contains("8 日"));

        // 💡 メモ
        int[] progress = MemoLogic.checklistProgress("☐ a\n☑ b\nメモ");
        check("checklist progress", progress[0] == 1 && progress[1] == 2);
        check("toggle line", MemoLogic.toggleLine("☐ a", 0).equals("☑ a"));
        check("preview", MemoLogic.preview("あ".repeat(10), 3).equals("あああ…"));

        // 💡 お小遣い帳
        check("csv escape", MoneyLogic.csvRow("2026-12-24", "食費", -500, "a,b")
                .equals("2026-12-24,食費,-500,\"a,b\""));
        check("daily budget", MoneyLogic.dailyBudget(3100, 22, 31)
                .contains("あと 10 日"));

        // 💡 習慣
        LocalDate today = LocalDate.of(2026, 12, 24);
        java.util.Set<String> done = new HashSet<>(Arrays.asList(
                "2026-12-24", "2026-12-23", "2026-12-22", "2026-12-20"));
        check("habit streak", HabitLogic.streak(done, today) == 3);
        check("habit last7", HabitLogic.last7Days(done, today) == 4);
        check("habit dots", HabitLogic.weekDots(done, today).endsWith("●"));

        // 💡 抽選
        List<String> names = LotteryLogic.parseNames("あ\nい、う,え");
        check("parse names", names.size() == 4);
        List<List<String>> teams = LotteryLogic.teams(names, 2, new Random(42));
        check("teams balanced",
                teams.get(0).size() == 2 && teams.get(1).size() == 2);
        check("shuffle keeps all",
                LotteryLogic.shuffled(names, new Random(1)).size() == 4);

        // 💡 文章整形
        check("katakana", TextLogic.toKatakana("まぶ").equals("マブ"));
        check("hiragana", TextLogic.toHiragana("マブ").equals("まぶ"));
        check("half width", TextLogic.toHalfWidth("ＡＢＣ１２３").equals("ABC123"));
        check("full width", TextLogic.toFullWidth("ABC").equals("ＡＢＣ"));
        check("dedupe", TextLogic.dedupeLines("a\nb\na").equals("a\nb"));
        check("sort lines", TextLogic.sortLines("b\na", false).equals("a\nb"));
        check("discord quote", TextLogic.discordQuote("a\nb").equals("> a\n> b"));
        check("numbered", TextLogic.numberedList("a\nb").equals("1. a\n2. b"));

        // 💡 健康
        check("bmi", HealthLogic.bmi(170, 65).contains("22.5"));
        check("bedtimes", HealthLogic.bedtimesForWake(LocalTime.of(7, 0))
                .contains("23:15"));
        check("wake times", HealthLogic.wakeTimesFromNow(LocalTime.of(23, 0))
                .contains("03:45"));

        // 💡 単語帳
        check("parse cards",
                FlashcardLogic.parseCards("apple,りんご\ncat、ねこ").size() == 2);

        // 💡 色見本
        check("contrast black white",
                Math.abs(PaletteLogic.contrastRatio("#000000", "#FFFFFF") - 21) < 0.1);
        check("harmony count",
                PaletteLogic.harmony("#7C6CF0", "triadic").length == 5);
        check("hex roundtrip",
                PaletteLogic.toHex(PaletteLogic.parseHex("#7c6cf0")).equals("#7C6CF0"));

        // 💡 防災
        check("morse sos", DisasterLogic.toMorse("SOS").equals("... --- ..."));
        check("energy ratio",
                DisasterLogic.magnitudeComparison(5, 6).contains("31.6"));
        check("energy", DisasterLogic.earthquakeEnergy(7).contains("ジュール"));

        // 💡 カウントダウン
        check("next yearly",
                CountdownLogic.nextYearly(LocalDate.of(2000, 1, 1),
                        LocalDate.of(2026, 12, 24)).equals(LocalDate.of(2027, 1, 1)));
        check("describe tomorrow",
                CountdownLogic.describe(LocalDate.of(2026, 12, 25),
                        LocalDate.of(2026, 12, 24)).equals("明日です"));

        // 💡 読書・料理
        check("reading progress", ReadingLogic.progressPercent(50, 200) == 25);
        check("spoon ml", CookingLogic.spoonToMl(2, 1, 1).contains("235"));
        check("ingredient", CookingLogic.ingredientGrams("砂糖", 2).contains("18"));
        check("scale", CookingLogic.scaleRecipe(2, 4).contains("2.00"));

        // 💡 電車・確率
        check("next train", TrainLogic.nextDepartures(
                TrainLogic.parseTimes("07:12, 07:31, 07:52"),
                LocalTime.of(7, 20)).contains("07:31"));
        check("gacha 3pct 100",
                Math.abs(ProbabilityLogic.atLeastOnce(3, 100) - 95.24) < 0.1);
        check("draws for 90", ProbabilityLogic.drawsFor(3, 90) == 76);

        // 💡 作業ログ・月齢・リバーシ
        check("duration", WorklogLogic.formatDuration(3661000).contains("1時間01分"));
        check("moon new", MoonLogic.moonAge(LocalDate.of(2000, 1, 6)) < 0.01);
        check("moon full illumination",
                MoonLogic.illumination(14.77) > 99);
        int[][] board = ReversiLogic.newBoard();
        check("reversi legal", ReversiLogic.legalMoves(board, ReversiLogic.BLACK).size() == 4);
        ReversiLogic.place(board, 2, 3, ReversiLogic.BLACK);
        check("reversi flip", ReversiLogic.count(board, ReversiLogic.BLACK) == 4);

        int[][] sudokuSolution = SudokuLogic.solution(new Random(1));
        check("sudoku solution", SudokuLogic.isComplete(sudokuSolution));
        int[][] sudokuPuzzle = SudokuLogic.puzzle(sudokuSolution, 40, new Random(2));
        int blanks = 0;
        for (int[] row : sudokuPuzzle) {
            for (int value : row) {
                if (value == 0) {
                    blanks++;
                }
            }
        }
        check("sudoku blanks", blanks == 40);
        boolean[][] mineBoard = MinesweeperLogic.placeMines(9, 10, 4, 4, new Random(3));
        int mineCount = 0;
        for (boolean[] row : mineBoard) {
            for (boolean mine : row) {
                if (mine) {
                    mineCount++;
                }
            }
        }
        check("mines count", mineCount == 10 && !mineBoard[4][4]);
        check("loan zero rate", Math.abs(LoanLogic.monthlyPayment(1200000, 0, 10) - 10000) < 0.01);
        check("loan balance end", LoanLogic.balanceAfter(30000000, 1.5, 35, 35 * 12) < 1);
        check("barcode valid", BarcodeLogic.isValid("MABU-2026") && !BarcodeLogic.isValid("まぶ"));
        check("barcode check", BarcodeLogic.checkChar("CODE39") == 'W');
        check("morse sos", MorseLogic.encode("SOS").equals("... --- ..."));
        check("morse decode", MorseLogic.decode("... --- ...").equals("SOS"));
        check("constellation", ConstellationLogic.sign(12, 24).equals("やぎ座")
                && ConstellationLogic.sign(8, 1).equals("しし座"));
        System.out.println("ALL " + passed + " TESTS PASSED");
    }
}
