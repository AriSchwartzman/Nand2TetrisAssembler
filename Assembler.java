import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

class Assembler {
    public static void main(String[] args) {
        Parser parser = new Parser();
        String fileName = args[0];
        File assemblyFile = new File(fileName);
        String binaryFileName = fileName.replace("asm", "hack");
        String binaryCode = "";

        try {
            File myObj = new File(binaryFileName); // Create File object
            if (myObj.createNewFile()) { // Try to create the file
                System.out.println("File created: " + myObj.getName());
            } else {
                System.out.println("File already exists.");
            }
        } catch (IOException e) {
            System.out.println("An error occurred.");
            e.printStackTrace(); // Print error details
        }

        String rawAssembly = parser.labelPass(assemblyFile);
        
        Scanner scanner = new Scanner(rawAssembly);
        while (scanner.hasNextLine()) {
            String data = scanner.nextLine();
            String command = data.contains("@") ? parser.parseACommand(data) : parser.parseCCommand(data);
            binaryCode = binaryCode + command + "\n";
        }
        scanner.close();

        binaryCode = binaryCode.substring(0, binaryCode.length() - 1);

        try {
            FileWriter myWriter = new FileWriter(binaryFileName);
            myWriter.write(binaryCode);
            myWriter.close(); // must close manually
            System.out.println("Successfully wrote to the file.");
        } catch (IOException e) {
            System.out.println("An error occurred.");
            e.printStackTrace();
        }
    }
    
    
}