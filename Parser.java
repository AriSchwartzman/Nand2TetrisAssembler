import java.util.HashMap;
import java.util.Scanner;
import java.io.File;
import java.io.FileNotFoundException;

public class Parser {
    private HashMap<String, String> comp = new HashMap<>();
    private HashMap<String, String> dest = new HashMap<>();
    private HashMap<String, String> jmp = new HashMap<>();
    private HashMap<String, Integer> symbolTable = new HashMap<>();
    private int varCounter;
    
    public Parser() {
        comp.put("0", "0101010");
        comp.put("1", "0111111");
        comp.put("-1", "0111010");
        comp.put("D", "0001100");
        comp.put("A", "0110000");
        comp.put("M", "1110000");
        comp.put("!D", "0001101");
        comp.put("!A", "0110001");
        comp.put("!M", "1110001");
        comp.put("-D", "0001111");
        comp.put("-A", "0110011");
        comp.put("-M", "1110011");
        comp.put("D+1", "0011111");
        comp.put("A+1", "0110111");
        comp.put("M+1", "1110111");
        comp.put("D-1", "0001110");
        comp.put("A-1", "0110010");
        comp.put("M-1", "1110010");
        comp.put("D+A", "0000010");
        comp.put("D+M", "1000010");
        comp.put("D-A", "0010011");
        comp.put("D-M", "1010011");
        comp.put("A-D", "0000111");
        comp.put("M-D", "1000111");
        comp.put("D&A", "0000000");
        comp.put("D&M", "1000000");
        comp.put("D|A", "0010101");
        comp.put("D|M", "1010101");

        dest.put("M", "001");
        dest.put("D", "010");
        dest.put("MD", "011");
        dest.put("A", "100");
        dest.put("AM", "101");
        dest.put("AD", "110");
        dest.put("AMD", "111");

        jmp.put("JGT", "001");
        jmp.put("JEQ", "010");
        jmp.put("JGE", "011");
        jmp.put("JLT", "100");
        jmp.put("JNE", "101");
        jmp.put("JLE", "110");
        jmp.put("JMP", "111");

        symbolTable.put("SP", 0);
        symbolTable.put("LCL", 1);
        symbolTable.put("ARG", 2);
        symbolTable.put("THIS", 3);
        symbolTable.put("THAT", 4);
        symbolTable.put("R0", 0);
        symbolTable.put("R1", 1);
        symbolTable.put("R2", 2);
        symbolTable.put("R3", 3);
        symbolTable.put("R4", 4);
        symbolTable.put("R5", 5);
        symbolTable.put("R6", 6);
        symbolTable.put("R7", 7);
        symbolTable.put("R8", 8);
        symbolTable.put("R9", 9);
        symbolTable.put("R10", 10);
        symbolTable.put("R11", 11);
        symbolTable.put("R12", 12);
        symbolTable.put("R13", 13);
        symbolTable.put("R14", 14);
        symbolTable.put("R15", 15);
        symbolTable.put("SCREEN", 16384);
        symbolTable.put("KBD", 24576);

        varCounter = 16;
    }

    public String prettify(String line) {
        // Eliminates comments
        if (line.contains("//")) {
            String[] dataWithComments = line.split("//");
            line = dataWithComments[0];
        }

        // Eliminates whitespace around command
        line = line.trim();

        return line;
    }

    public String parseACommand(String command) {
        String aCommand;
        String numberString = command.substring(1);
        int decimal;
        if (isInteger(numberString)) {
            decimal = Integer.parseInt(numberString);
        }
        else {
            decimal = parseVariable(numberString);
        }
        aCommand = Integer.toBinaryString(decimal);
        int numberOfZeroes = 16 - aCommand.length();
        String zeroes = "0".repeat(numberOfZeroes);
        aCommand = zeroes.concat(aCommand);
        return aCommand;
    }

    public String parseCCommand(String command) {
        String cCommand;
        String compBinary;
        String destBinary;
        String jmpBinary;
        if (command.contains("=")) {
            String[] splitCommand = command.split("=");
            destBinary = dest.get(splitCommand[0]);
            if (splitCommand[1].contains(";")) {
                String[] splitCommand1 = splitCommand[1].split(";");
                compBinary = comp.get(splitCommand1[0]);
                jmpBinary = jmp.get(splitCommand1[1]);
            } else {
                compBinary = comp.get(splitCommand[1]);
                jmpBinary = "000";
            }
        } else if (command.contains(";")) {
            destBinary = "000";
            String[] splitCommand = command.split(";");
            compBinary = comp.get(splitCommand[0]);
            jmpBinary = jmp.get(splitCommand[1]);
        } else {
            destBinary = "000";
            jmpBinary = "000";
            compBinary = comp.get(command);
        }

        cCommand = "111" + compBinary + destBinary + jmpBinary;
        return cCommand;
    }

    public String labelPass(File assemblyFile) {
        String noLabels = "";
        try (Scanner scanner = new Scanner(assemblyFile)) {
            int counter = 0;
            while (scanner.hasNextLine()) {
                // Reads next line in assembly file
                String data = scanner.nextLine();

                data = prettify(data);

                if (!data.isBlank()) {
                    if (data.substring(0, 1).equals("(")) {
                        parseLabel(data, counter);
                    } else {
                        noLabels = noLabels + data + "\n";
                        counter++;
                    }
                }
            }
            
        } catch (FileNotFoundException error) {
            System.out.println("File not found");
            error.printStackTrace();
        }
        
        return noLabels.substring(0, noLabels.length() - 1);
    }

    public void parseLabel(String label, int counter) {
        String word = label.substring(1, label.length() - 1);
        symbolTable.put(word, Integer.valueOf(counter));
    }

    private boolean isInteger(String input) {
        try {
            Integer.parseInt(input);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private int parseVariable(String variable) {
        if (symbolTable.containsKey(variable)) {
            return symbolTable.get(variable);
        }
        else {
            symbolTable.put(variable, varCounter);
            varCounter++;
            return varCounter - 1;
        }
    }
    

}
