import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Scanner;

public class Project1 {
    public static int[][] matrixA, matrixB, result;
    public static int input = 2;
    public static double totalMilliStrass;

    public void matrix(int n, String file) {
        matrixA = new int[n][n];
        matrixB = new int[n][n];
        int cols = 0;

        try (BufferedReader read = new BufferedReader(new FileReader(file))) {
            String line;
            for (int rows = 0; rows < n; rows++) {
                line = read.readLine();

                if (line == null) {
                    System.out.println("not enough rows");
                    return;
                }
                readFile(line, matrixA, rows, cols, n);
            }

            String blankLine;
            do {
                blankLine = read.readLine();
            } while (blankLine != null && blankLine.trim().isEmpty());

            for (int rows = 0; rows < n; rows++) {
                line = read.readLine();

                if (line == null) {
                    System.out.println("not enough rows");
                    return;
                }
                readFile(line, matrixB, rows, cols, n);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void readFile (String line,int[][] matrix, int rows, int cols, int n){
        // looked this up bc i had no idea why it was not reading only the first line
        // it said it was a BOM value, but I've never heard of it until now
        line = line.replaceFirst("^\uFEFF", "");
        String[] tokens = line.split("\\s*,\\s*");

        for (String token : tokens) {
            if (cols >= n) {
                System.out.println("too many columns");
                break;
            }
            if (token.isEmpty()) {
                continue; //skip empty token
            }
            try {
                matrix[rows][cols] = Integer.parseInt(token);
                cols++;
            } catch (NumberFormatException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public static void bruteForce(int n, int[][] matrixA, int[][] matrixB) {
        result = new int[n][n];
        long startTime = System.nanoTime();

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                for (int k = 0; k < n; k++) {
                    result[i][j] += ((matrixA[i][k] * matrixB[k][j]));
                }
            }
        }

        double totalMilli = (System.nanoTime() - startTime) / 1_000_000.0;
        printResult(n);
    }

    public static int[][] strass(int[][] matrixA, int[][] matrixB, int input){
        int n = matrixA.length;

        if (n <= input) {
            int[][] result = new int[n][n];
            for (int i = 0; i < n; i++)
                for (int j = 0; j < n; j++)
                    for (int k = 0; k < n; k++)
                        result[i][j] += matrixA[i][k] * matrixB[k][j];
            return result;
        }

        // split em up
        int split = n / 2;
        int[][] a11 = new int[split][split], a12 = new int[split][split], a21 = new int[split][split], a22 = new int[split][split];
        int[][] b11 = new int[split][split], b12 = new int[split][split], b21 = new int[split][split], b22 = new int[split][split];

        for (int i = 0; i < split; i++) {
            for (int j = 0; j < split; j++) {
                a11[i][j] = matrixA[i][j];
                a12[i][j] = matrixA[i][j + split];
                a21[i][j] = matrixA[i + split][j];
                a22[i][j] = matrixA[i + split][j + split];

                b11[i][j] = matrixB[i][j];
                b12[i][j] = matrixB[i][j + split];
                b21[i][j] = matrixB[i + split][j];
                b22[i][j] = matrixB[i + split][j + split];
            }
        }

        // all the m matrices from the slides
        int[][] m1 = strass(adding(a11, a22), adding(b11, b22), input);
        int[][] m2 = strass(adding(a21,a22), b11, input);
        int[][] m3 = strass(a11, subtracting(b12, b22), input);
        int[][] m4 = strass(a22, subtracting(b21, b11), input);
        int[][] m5 = strass(adding(a11, a12), b22, input);
        int[][] m6 = strass(subtracting(a21, a11), adding(b11, b12), input);
        int[][] m7 = strass(subtracting(a12, a22), adding(b21, b22), input);

        // all the c matrices from the slides
        int[][] c11 = adding(subtracting(adding(m1, m4), m5), m7);
        int[][] c12 = adding(m3, m5);
        int[][] c21 = adding(m2, m4);
        int[][] c22 = subtracting(adding(adding(m1, m3), m6), m2);

        return combine(c11, c12, c21, c22, split);
    }

    // system.arraycopy stuff is from the internet since I couldn't figure out why my brute force was better after a few hours
    // it handles data partitioning, and it puts the matrices back to get more efficiently

    private static int[][] combine(int[][] c11, int[][] c12, int[][] c21, int[][] c22, int half) {
        int n = half * 2;
        int[][] result = new int[n][n];

        for (int i = 0; i < half; i++) {
            System.arraycopy(c11[i], 0, result[i], 0, half);
            System.arraycopy(c12[i], 0, result[i], half, half);
            System.arraycopy(c21[i], 0, result[i + half], 0, half);
            System.arraycopy(c22[i], 0, result[i + half], half, half);
        }
        return result;
    }

    // getting the switch over value
    public static int[][] combinedWInput(int[][] matrixA, int[][] matrixB) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Enter input for brute force (default 2): ");
        String strInput = scanner.nextLine().trim();

        int input = 2;  // Default value
        if (!strInput.isEmpty()) {
            try {
                input = Integer.parseInt(strInput);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Using default 2.");
            }
        }

        long startTime = System.nanoTime();
        int[][] result = strass(matrixA, matrixB, input);
        long endTime = System.nanoTime();

        totalMilliStrass = (endTime - startTime) / 1_000_000.0;

        return result;
    }

    // matrix operations
    public static int[][] adding(int[][] matrixA, int[][] matrixB) {
        int n = matrixA.length;
        int[][] sum = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                sum[i][j] += matrixA[i][j] + matrixB[i][j];
            }
        }
        return sum;
    }

    public static int[][] subtracting(int[][] matrixA, int[][] matrixB) {
        int n = matrixA.length;
        int[][] diff = new int[n][n];
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                diff[i][j] += matrixA[i][j] - matrixB[i][j];
            }
        }
        return diff;
    }

    private static void printResult(int n) {
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                System.out.print(result[i][j] + " ");
            }
            System.out.println();
        }
    }

    public static void main(String[] args) {
        String file = args[0];
        int n = (int) Math.pow(2, Integer.parseInt(args[1]));

        Project1 project1 = new Project1();
        project1.matrix(n, file);

        // Time stuff + running algorithms
        long start = System.nanoTime();
        bruteForce(n, matrixA, matrixB);
        double bruteTime = (System.nanoTime() - start) / 1_000_000.0;

        start = System.nanoTime();
        result = strass(matrixA, matrixB, input);
        double strassenTime = (System.nanoTime() - start) / 1_000_000.0;

        result = combinedWInput(matrixA, matrixB);
        printResult(n);

        System.out.println("\nBrute force time: " + bruteTime + " milliseconds");
        System.out.println("\nStrassen time: " + strassenTime + " milliseconds");
        System.out.println("\nCombined time: " + totalMilliStrass + " milliseconds");
    }
}